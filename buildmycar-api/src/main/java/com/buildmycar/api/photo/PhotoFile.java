package com.buildmycar.api.photo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.springframework.data.domain.Persistable;

/** Los dos tamaños de una foto, en JPEG. */
@Entity
@Table(name = "photo_files")
class PhotoFile implements Persistable<Long> {

	private static final int MEDIUMBLOB = 16_777_215;

	@Id
	private Long photoId;

	@Column(nullable = false, updatable = false, length = MEDIUMBLOB)
	private byte[] image;

	@Column(nullable = false, updatable = false, length = MEDIUMBLOB)
	private byte[] thumbnail;

	protected PhotoFile() {
	}

	PhotoFile(Long photoId, ProcessedImage image) {
		this.photoId = photoId;
		this.image = image.full();
		this.thumbnail = image.thumbnail();
	}

	@Override
	public Long getId() {
		return photoId;
	}

	/** Solo se crea, nunca se modifica: así se inserta sin buscar antes si ya existe. */
	@Override
	public boolean isNew() {
		return true;
	}
}
