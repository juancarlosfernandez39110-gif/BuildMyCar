package com.buildmycar.api.part;

import java.util.List;
import java.util.stream.Stream;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildmycar.api.modification.ModificationCategory;
import com.buildmycar.api.modification.ModificationRequest;
import com.buildmycar.api.modification.ModificationResponse;
import com.buildmycar.api.modification.ModificationService;
import com.buildmycar.api.modification.ModificationStatus;

/** El usuario del token ve el catálogo y sus piezas personales, y solo puede cambiar las suyas. */
@Service
public class PartService {

	static final int MAX_RESULTS = 100;

	private static final Sort ORDER = Sort.by("brand", "name", "id");

	private final PartRepository parts;
	private final ModificationService modifications;

	public PartService(PartRepository parts, ModificationService modifications) {
		this.parts = parts;
		this.modifications = modifications;
	}

	/** Todas las palabras del texto deben aparecer, en cualquier orden, en la marca o en el nombre. */
	public PartSearchResponse search(Long userId, String text, ModificationCategory category, boolean onlyOwn) {
		Specification<Part> filter = PartSpecifications.ownedBy(userId);
		if (!onlyOwn) {
			filter = filter.or(PartSpecifications.official());
		}
		if (category != null) {
			filter = filter.and(PartSpecifications.inCategory(category));
		}
		if (text != null && !text.isBlank()) {
			for (String word : text.strip().split("\\s+")) {
				filter = filter.and(PartSpecifications.contains(word));
			}
		}
		List<Part> found = parts.findBy(filter, query -> query.sortBy(ORDER).limit(MAX_RESULTS + 1).all());
		return new PartSearchResponse(found.stream().limit(MAX_RESULTS).map(PartResponse::from).toList(),
				found.size() > MAX_RESULTS);
	}

	/** Todo el catálogo y las últimas piezas personales, para que la IA elija entre ellas. */
	public List<PartResponse> listForSuggestions(Long userId) {
		return Stream.concat(parts.findByUserIdIsNull().stream(),
				parts.findTop100ByUserIdOrderByIdDesc(userId).stream()).map(PartResponse::from).toList();
	}

	public PartResponse get(Long userId, Long partId) {
		return PartResponse.from(findVisible(userId, partId));
	}

	public PartResponse create(Long userId, PartRequest request) {
		return PartResponse.from(parts.save(new Part(userId, request)));
	}

	@Transactional
	public PartResponse update(Long userId, Long partId, PartRequest request) {
		Part part = findOwned(userId, partId);
		part.update(request);
		return PartResponse.from(part);
	}

	@Transactional
	public void delete(Long userId, Long partId) {
		parts.delete(findOwned(userId, partId));
	}

	/** Copia la pieza como modificación planificada: si después cambia su precio, el proyecto no se altera. */
	@Transactional
	public ModificationResponse addToProject(Long userId, Long projectId, AddPartRequest request) {
		Part part = findVisible(userId, request.partId());
		return modifications.create(userId, projectId, new ModificationRequest(part.fullName(), part.getCategory(),
				ModificationStatus.PLANNED, request.quantity(), part.getPrice(), null));
	}

	private Part findVisible(Long userId, Long partId) {
		return parts.findVisible(partId, userId).orElseThrow(PartNotFoundException::new);
	}

	private Part findOwned(Long userId, Long partId) {
		Part part = findVisible(userId, partId);
		if (part.isOfficial()) {
			throw new ReadOnlyPartException();
		}
		return part;
	}
}
