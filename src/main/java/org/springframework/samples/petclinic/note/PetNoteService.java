package org.springframework.samples.petclinic.note;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PetNoteService {

	public static final int MAX_CONTENT_LENGTH = 1000;

	private final PetNoteRepository noteRepository;

	public PetNoteService(PetNoteRepository noteRepository) {
		this.noteRepository = noteRepository;
	}

	@Transactional(readOnly = true)
	public List<PetNote> getNotesForPet(Integer petId) {
		validatePetId(petId);
		return this.noteRepository.findByPetIdOrderByCreatedAtDescIdDesc(petId);
	}

	@Transactional(readOnly = true)
	public Map<Integer, List<PetNote>> getNotesMapForPets(Collection<Integer> petIds) {
		if (petIds == null || petIds.isEmpty()) {
			return Collections.emptyMap();
		}
		Map<Integer, List<PetNote>> result = new HashMap<>();
		for (Integer petId : petIds) {
			if (petId != null) {
				result.put(petId, this.noteRepository.findByPetIdOrderByCreatedAtDescIdDesc(petId));
			}
		}
		return result;
	}

	@Transactional
	public PetNote addNote(Integer petId, String rawContent) {
		validatePetId(petId);
		String content = validateContent(rawContent);
		PetNote note = new PetNote();
		note.setPetId(petId);
		note.setContent(content);
		note.setCreatedAt(LocalDateTime.now());
		return this.noteRepository.save(note);
	}

	@Transactional
	public PetNote updateNote(Integer petId, Integer noteId, String rawContent) {
		validatePetId(petId);
		String content = validateContent(rawContent);
		PetNote note = this.noteRepository.findByIdAndPetId(noteId, petId)
			.orElseThrow(() -> new IllegalArgumentException("Заметка не найдена для указанного питомца."));
		note.setContent(content);
		return this.noteRepository.save(note);
	}

	@Transactional
	public void deleteNote(Integer petId, Integer noteId) {
		validatePetId(petId);
		PetNote note = this.noteRepository.findByIdAndPetId(noteId, petId)
			.orElseThrow(() -> new IllegalArgumentException("Заметка не найдена для указанного питомца."));
		this.noteRepository.delete(note);
	}

	private void validatePetId(Integer petId) {
		if (petId == null || petId <= 0) {
			throw new IllegalArgumentException("Некорректный идентификатор питомца.");
		}
	}

	private String validateContent(String rawContent) {
		if (rawContent == null || rawContent.trim().isEmpty()) {
			throw new IllegalArgumentException("Текст заметки не может быть пустым.");
		}
		String trimmed = rawContent.trim();
		if (trimmed.length() > MAX_CONTENT_LENGTH) {
			throw new IllegalArgumentException(
					"Длина заметки не должна превышать " + MAX_CONTENT_LENGTH + " символов.");
		}
		return trimmed;
	}

}
