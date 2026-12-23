package com.buildmycar.app.video;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.media.Image;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecInfo.CodecCapabilities;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.media.MediaMuxer;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

/** Crea el MP4 en el propio móvil, en H.264, que es lo que piden Instagram y TikTok. */
final class VideoEncoder {

    private static final int FRAMES_PER_SECOND = 30;
    private static final int BITS_PER_SECOND = 8_000_000;
    private static final int WAIT_MICROS = 10_000;
    /**
     * Tamaños que se prueban, por si el móvil no llega al primero. Algunos no admiten vídeos más altos que anchos: se
     * crea tumbado, con el aviso de girarlo al verlo, como hacen las cámaras de los móviles.
     */
    private static final int[][] SIZES = {{1080, 1920}, {1920, 1080}, {720, 1280}, {1280, 720}};

    private final VideoPainter painter;
    private final BooleanSupplier cancelled;
    private final IntConsumer onPercent;
    private final MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
    private int track = -1;

    VideoEncoder(VideoPainter painter, BooleanSupplier cancelled, IntConsumer onPercent) {
        this.painter = painter;
        this.cancelled = cancelled;
        this.onPercent = onPercent;
    }

    /** Tarda: no llamar desde el hilo de la pantalla. Si se cancela, el archivo queda a medias. */
    void encodeTo(File file) throws IOException {
        for (int[] size : SIZES) {
            String name = encoderFor(size[0], size[1]);
            if (name != null) {
                encode(name, size[0], size[1], file);
                return;
            }
        }
        throw new IOException("El móvil no tiene un codificador H.264 compatible");
    }

    private static String encoderFor(int width, int height) {
        for (MediaCodecInfo codec : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()) {
            if (!codec.isEncoder()) {
                continue;
            }
            for (String type : codec.getSupportedTypes()) {
                if (type.equalsIgnoreCase(MediaFormat.MIMETYPE_VIDEO_AVC)) {
                    CodecCapabilities can = codec.getCapabilitiesForType(type);
                    if (acceptsImages(can) && can.getVideoCapabilities().isSizeSupported(width, height)) {
                        return codec.getName();
                    }
                }
            }
        }
        return null;
    }

    private static boolean acceptsImages(CodecCapabilities can) {
        for (int format : can.colorFormats) {
            if (format == CodecCapabilities.COLOR_FormatYUV420Flexible) {
                return true;
            }
        }
        return false;
    }

    private void encode(String name, int width, int height, File file) throws IOException {
        MediaFormat format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height);
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, CodecCapabilities.COLOR_FormatYUV420Flexible);
        format.setInteger(MediaFormat.KEY_BIT_RATE, BITS_PER_SECOND);
        format.setInteger(MediaFormat.KEY_FRAME_RATE, FRAMES_PER_SECOND);
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1);
        format.setInteger(MediaFormat.KEY_COLOR_STANDARD, MediaFormat.COLOR_STANDARD_BT709);
        format.setInteger(MediaFormat.KEY_COLOR_RANGE, MediaFormat.COLOR_RANGE_LIMITED);
        format.setInteger(MediaFormat.KEY_COLOR_TRANSFER, MediaFormat.COLOR_TRANSFER_SDR_VIDEO);

        MediaCodec codec = MediaCodec.createByCodecName(name);
        try {
            MediaMuxer muxer = new MediaMuxer(file.getPath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            try {
                muxer.setOrientationHint(width > height ? 90 : 0);
                codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
                codec.start();
                sendFrames(codec, muxer, width, height);
                if (!cancelled.getAsBoolean()) {
                    muxer.stop();
                }
            } finally {
                muxer.release();
            }
        } finally {
            codec.release();
        }
    }

    private void sendFrames(MediaCodec codec, MediaMuxer muxer, int width, int height) {
        Bitmap frame = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(frame);
        if (width > height) {
            canvas.translate(0, height);
            canvas.rotate(-90);
        }
        float scale = (float) Math.min(width, height) / VideoPainter.WIDTH;
        canvas.scale(scale, scale);
        int[] pixels = new int[width * height];
        int frames = Math.round(painter.length() * FRAMES_PER_SECOND);

        for (int sent = 0; sent <= frames && !cancelled.getAsBoolean(); ) {
            int input = codec.dequeueInputBuffer(WAIT_MICROS);
            if (input >= 0) {
                long micros = sent * 1_000_000L / FRAMES_PER_SECOND;
                if (sent == frames) {
                    codec.queueInputBuffer(input, 0, 0, micros, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                } else {
                    painter.draw(canvas, (float) sent / FRAMES_PER_SECOND);
                    frame.getPixels(pixels, 0, width, 0, 0, width, height);
                    Image.Plane[] planes = codec.getInputImage(input).getPlanes();
                    writeLuma(pixels, width, height, planes[0].getBuffer(), planes[0].getRowStride());
                    writeChroma(pixels, width, height, planes[1].getBuffer(), planes[1].getRowStride(),
                            planes[1].getPixelStride(), planes[2].getBuffer(), planes[2].getRowStride(),
                            planes[2].getPixelStride());
                    codec.queueInputBuffer(input, 0, pixels.length * 3 / 2, micros, 0);
                    onPercent.accept(100 * (sent + 1) / frames);
                }
                sent++;
            }
            save(codec, muxer, 0);
        }
        while (!cancelled.getAsBoolean() && !save(codec, muxer, WAIT_MICROS)) {
            // El codificador todavía está terminando los últimos fotogramas.
        }
    }

    /** Guarda lo que el codificador tenga listo. Devuelve true cuando ha terminado del todo. */
    private boolean save(MediaCodec codec, MediaMuxer muxer, int waitMicros) {
        while (true) {
            int output = codec.dequeueOutputBuffer(info, waitMicros);
            if (output == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                track = muxer.addTrack(codec.getOutputFormat());
                muxer.start();
            } else if (output >= 0) {
                // Los datos de configuración ya van en el formato de la pista.
                boolean isConfig = (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0;
                if (!isConfig && info.size > 0) {
                    muxer.writeSampleData(track, codec.getOutputBuffer(output), info);
                }
                codec.releaseOutputBuffer(output, false);
                if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    return true;
                }
            } else if (output == MediaCodec.INFO_TRY_AGAIN_LATER) {
                return false;
            }
        }
    }

    /** Brillo de cada punto, con las fórmulas de BT.709 en rango limitado. */
    static void writeLuma(int[] pixels, int width, int height, ByteBuffer luma, int stride) {
        byte[] row = new byte[width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int color = pixels[y * width + x];
                int red = color >> 16 & 0xFF;
                int green = color >> 8 & 0xFF;
                int blue = color & 0xFF;
                row[x] = (byte) ((47 * red + 157 * green + 16 * blue + 128 >> 8) + 16);
            }
            luma.position(y * stride);
            luma.put(row);
        }
    }

    /** Color de cada grupo de 2 × 2 puntos. */
    static void writeChroma(int[] pixels, int width, int height, ByteBuffer blues, int blueStride, int blueStep,
            ByteBuffer reds, int redStride, int redStep) {
        for (int y = 0; y < height / 2; y++) {
            for (int x = 0; x < width / 2; x++) {
                int first = y * 2 * width + x * 2;
                int red = 0;
                int green = 0;
                int blue = 0;
                for (int i = 0; i < 4; i++) {
                    int color = pixels[first + (i & 1) + (i >> 1) * width];
                    red += color >> 16 & 0xFF;
                    green += color >> 8 & 0xFF;
                    blue += color & 0xFF;
                }
                blues.put(y * blueStride + x * blueStep,
                        (byte) ((-26 * red - 86 * green + 112 * blue + 512 >> 10) + 128));
                reds.put(y * redStride + x * redStep,
                        (byte) ((112 * red - 102 * green - 10 * blue + 512 >> 10) + 128));
            }
        }
    }
}
