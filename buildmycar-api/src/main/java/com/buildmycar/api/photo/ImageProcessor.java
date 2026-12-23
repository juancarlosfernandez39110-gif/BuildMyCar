package com.buildmycar.api.photo;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Set;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;
import javax.imageio.stream.MemoryCacheImageOutputStream;

import org.springframework.stereotype.Component;

/**
 * Comprueba que el archivo es de verdad una foto y la vuelve a crear en dos tamaños. Nunca se guarda el archivo
 * recibido: así se descarta cualquier contenido oculto, incluido el lugar donde se hizo la foto.
 */
@Component
class ImageProcessor {

	static final int FULL_SIDE = 2048;
	static final int THUMBNAIL_SIDE = 640;
	/** Se comprueba antes de abrir la imagen: un archivo pequeño puede ocupar muchísima memoria al abrirse. */
	private static final long MAX_PIXELS = 25_000_000;
	private static final int MAX_RATIO = 10;
	private static final Set<String> FORMATS = Set.of("jpeg", "png");

	ProcessedImage process(byte[] file) {
		BufferedImage original = read(file);
		BufferedImage full = scale(original, FULL_SIDE);
		return new ProcessedImage(toJpeg(full), toJpeg(scale(full, THUMBNAIL_SIDE)), full.getWidth(),
				full.getHeight());
	}

	private static BufferedImage read(byte[] file) {
		try (ImageInputStream input = new MemoryCacheImageInputStream(new ByteArrayInputStream(file))) {
			Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
			if (!readers.hasNext()) {
				throw unreadable();
			}
			ImageReader reader = readers.next();
			try {
				if (!FORMATS.contains(reader.getFormatName().toLowerCase())) {
					throw unreadable();
				}
				reader.setInput(input, true, true);
				checkSize(reader.getWidth(0), reader.getHeight(0));
				return reader.read(0);
			} finally {
				reader.dispose();
			}
		} catch (IOException | IllegalArgumentException | IndexOutOfBoundsException | NegativeArraySizeException ex) {
			// Los lectores de Java lanzan cualquiera de estos errores con archivos dañados.
			throw unreadable();
		}
	}

	private static void checkSize(int width, int height) {
		if ((long) width * height > MAX_PIXELS) {
			throw new InvalidImageException("La foto tiene demasiada resolución. El máximo son 25 megapíxeles");
		}
		if (Math.max(width, height) > (long) MAX_RATIO * Math.min(width, height)) {
			throw new InvalidImageException("La foto es demasiado alargada");
		}
	}

	private static InvalidImageException unreadable() {
		return new InvalidImageException("El archivo no es una foto JPEG o PNG válida");
	}

	/** Reduce la imagen si hace falta, sin ampliarla nunca, y rellena de negro lo transparente. */
	private static BufferedImage scale(BufferedImage image, int maxSide) {
		double factor = Math.min(1, (double) maxSide / Math.max(image.getWidth(), image.getHeight()));
		int width = Math.max(1, (int) Math.round(image.getWidth() * factor));
		int height = Math.max(1, (int) Math.round(image.getHeight() * factor));
		BufferedImage current = image;
		// A mitades: reducir mucho de una sola vez deja bordes dentados.
		while (current.getWidth() / 2 > width && current.getHeight() / 2 > height) {
			current = draw(current, current.getWidth() / 2, current.getHeight() / 2);
		}
		return draw(current, width, height);
	}

	private static BufferedImage draw(BufferedImage image, int width, int height) {
		BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = result.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		graphics.drawImage(image, 0, 0, width, height, Color.BLACK, null);
		graphics.dispose();
		return result;
	}

	private static byte[] toJpeg(BufferedImage image) {
		ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try (MemoryCacheImageOutputStream output = new MemoryCacheImageOutputStream(bytes)) {
			ImageWriteParam params = writer.getDefaultWriteParam();
			params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
			params.setCompressionQuality(0.85f);
			writer.setOutput(output);
			writer.write(null, new IIOImage(image, null, null), params);
		} catch (IOException ex) {
			throw new IllegalStateException("No se ha podido crear el JPEG", ex);
		} finally {
			writer.dispose();
		}
		return bytes.toByteArray();
	}
}
