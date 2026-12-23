package com.buildmycar.app.photo;

import java.io.IOException;

/** No se puede abrir la foto elegida. Es una IOException porque OkHttp solo admite esos fallos al enviar. */
public class UnreadablePhotoException extends IOException {

    UnreadablePhotoException(Throwable cause) {
        super(cause);
    }
}
