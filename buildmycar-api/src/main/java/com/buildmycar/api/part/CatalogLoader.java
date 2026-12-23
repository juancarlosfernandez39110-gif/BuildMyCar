package com.buildmycar.api.part;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/** Al arrancar, deja el catálogo igual que su archivo. No toca las piezas personales. */
@Component
class CatalogLoader implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(CatalogLoader.class);

	private final PartRepository parts;
	private final TransactionTemplate transaction;
	private final Resource file;

	CatalogLoader(PartRepository parts, TransactionTemplate transaction,
			@Value("classpath:catalog/parts.csv") Resource file) {
		this.parts = parts;
		this.transaction = transaction;
		this.file = file;
	}

	@Override
	public void run(ApplicationArguments args) throws IOException {
		List<CatalogRow> rows = CatalogFile.parse(decode(file.getContentAsByteArray()));
		transaction.executeWithoutResult(status -> synchronize(rows));
		log.info("Catálogo cargado: {} piezas", rows.size());
	}

	/** Actualiza, añade y borra lo necesario. Los proyectos guardan una copia, así que nada de esto los altera. */
	void synchronize(List<CatalogRow> rows) {
		Map<String, Part> obsolete = new HashMap<>();
		for (Part part : parts.findByUserIdIsNull()) {
			obsolete.put(CatalogRow.key(part.getBrand(), part.getName()), part);
		}
		for (CatalogRow row : rows) {
			Part existing = obsolete.remove(CatalogRow.key(row.brand(), row.name()));
			if (existing == null) {
				parts.save(new Part(row));
			} else {
				existing.update(row);
			}
		}
		parts.deleteAll(obsolete.values());
	}

	static String decode(byte[] content) {
		try {
			return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(content)).toString();
		} catch (CharacterCodingException ex) {
			throw new IllegalStateException(
					"Catálogo de piezas: guarda el archivo como «CSV UTF-8» para no perder las tildes", ex);
		}
	}
}
