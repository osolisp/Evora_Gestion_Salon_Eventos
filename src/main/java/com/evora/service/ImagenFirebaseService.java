package com.evora.service;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Almacenamiento en Firebase Storage (se activa con evora.almacenamiento=firebase). */
@Service
@ConditionalOnProperty(name = "evora.almacenamiento", havingValue = "firebase")
public class ImagenFirebaseService implements AlmacenImagenService {

    private final Storage storage;
    private final String bucketName;
    private final String storagePath;

    public ImagenFirebaseService(Storage storage,
            @Value("${firebase.bucket.name}") String bucketName,
            @Value("${firebase.storage.path}") String storagePath) {
        this.storage = storage;
        this.bucketName = bucketName;
        this.storagePath = storagePath;
    }

    @Override
    public String guardar(MultipartFile archivo, String carpeta) throws IOException {
        String extension = ImagenLocalService.extension(archivo);
        BlobId blobId = BlobId.of(bucketName, storagePath + "/" + carpeta + "/" + UUID.randomUUID() + extension);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId).setContentType(archivo.getContentType()).build();
        try {
            storage.create(blobInfo, archivo.getBytes());
            // URL firmada con caducidad de 5 anios, como en clases
            return storage.signUrl(blobInfo, 1825, TimeUnit.DAYS).toString();
        } catch (RuntimeException e) {
            throw new IOException("No fue posible almacenar la imagen en Firebase.", e);
        }
    }
}
