package com.buildmycar.api.photo;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.buildmycar.api.car.CarNotFoundException;
import com.buildmycar.api.car.CarRepository;
import com.buildmycar.api.project.Project;
import com.buildmycar.api.project.ProjectNotFoundException;
import com.buildmycar.api.project.ProjectRepository;

/** Todas las operaciones reciben el usuario del token y solo alcanzan fotos de sus propios coches. */
@Service
public class PhotoService {

	private final PhotoRepository photos;
	private final PhotoFileRepository files;
	private final CarRepository cars;
	private final ProjectRepository projects;
	private final ImageProcessor images;
	private final TransactionTemplate transaction;

	PhotoService(PhotoRepository photos, PhotoFileRepository files, CarRepository cars, ProjectRepository projects,
			ImageProcessor images, TransactionTemplate transaction) {
		this.photos = photos;
		this.files = files;
		this.cars = cars;
		this.projects = projects;
		this.images = images;
		this.transaction = transaction;
	}

	/** Todas las fotos del coche, incluidas las de sus proyectos. */
	public List<PhotoResponse> listOfCar(Long userId, Long carId) {
		requireOwnedCar(userId, carId);
		return photos.findByCarIdOrderByTakenOnDescIdDesc(carId).stream().map(PhotoResponse::from).toList();
	}

	public List<PhotoResponse> listOfProject(Long userId, Long projectId) {
		findOwnedProject(userId, projectId);
		return photos.findByProjectIdOrderByTakenOnDescIdDesc(projectId).stream().map(PhotoResponse::from).toList();
	}

	public PhotoResponse addToCar(Long userId, Long carId, PhotoRequest request, byte[] file) {
		requireOwnedCar(userId, carId);
		ProcessedImage image = images.process(file);
		return save(new Photo(carId, request, image), image);
	}

	public PhotoResponse addToProject(Long userId, Long projectId, PhotoRequest request, byte[] file) {
		Project project = findOwnedProject(userId, projectId);
		ProcessedImage image = images.process(file);
		return save(new Photo(project, request, image), image);
	}

	public PhotoResponse get(Long userId, Long photoId) {
		return PhotoResponse.from(findOwned(userId, photoId));
	}

	public byte[] image(Long userId, Long photoId) {
		return files.findOwnedImage(photoId, userId).orElseThrow(PhotoNotFoundException::new);
	}

	public byte[] thumbnail(Long userId, Long photoId) {
		return files.findOwnedThumbnail(photoId, userId).orElseThrow(PhotoNotFoundException::new);
	}

	@Transactional
	public PhotoResponse update(Long userId, Long photoId, PhotoRequest request) {
		Photo photo = findOwned(userId, photoId);
		photo.update(request);
		return PhotoResponse.from(photo);
	}

	/** La base de datos borra también sus imágenes. */
	@Transactional
	public void delete(Long userId, Long photoId) {
		photos.delete(findOwned(userId, photoId));
	}

	/** La transacción empieza aquí, con la imagen ya preparada, para no ocupar una conexión mientras tanto. */
	private PhotoResponse save(Photo photo, ProcessedImage image) {
		return transaction.execute(status -> {
			photos.save(photo);
			files.save(new PhotoFile(photo.getId(), image));
			return PhotoResponse.from(photo);
		});
	}

	private void requireOwnedCar(Long userId, Long carId) {
		if (!cars.existsByIdAndUserId(carId, userId)) {
			throw new CarNotFoundException();
		}
	}

	private Project findOwnedProject(Long userId, Long projectId) {
		return projects.findOwned(projectId, userId).orElseThrow(ProjectNotFoundException::new);
	}

	private Photo findOwned(Long userId, Long photoId) {
		return photos.findOwned(photoId, userId).orElseThrow(PhotoNotFoundException::new);
	}
}
