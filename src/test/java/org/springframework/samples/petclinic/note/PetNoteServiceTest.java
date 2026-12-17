package org.springframework.samples.petclinic.note;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PetNoteServiceTest {

	@Mock
	private PetNoteRepository noteRepository;

	@InjectMocks
	private PetNoteService noteService;

	@Test
	void tc01_addValidNote_savesTrimmedContentWithDate() {
		when(this.noteRepository.save(any(PetNote.class))).thenAnswer(inv -> inv.getArgument(0));

		PetNote saved = this.noteService.addNote(1, "  Аллергия на курицу  ");

		assertEquals(1, saved.getPetId());
		assertEquals("Аллергия на курицу", saved.getContent());
		assertNotNull(saved.getCreatedAt());
		verify(this.noteRepository).save(any(PetNote.class));
	}

	@Test
	void tc02_getNotesForPet_usesNewestFirstOrdering() {
		PetNote n2 = new PetNote();
		n2.setId(2);
		n2.setPetId(1);
		n2.setContent("Прививка в марте");
		n2.setCreatedAt(LocalDateTime.of(2026, 12, 17, 11, 0));

		PetNote n1 = new PetNote();
		n1.setId(1);
		n1.setPetId(1);
		n1.setContent("Аллергия на курицу");
		n1.setCreatedAt(LocalDateTime.of(2026, 12, 17, 10, 0));

		when(this.noteRepository.findByPetIdOrderByCreatedAtDescIdDesc(1)).thenReturn(List.of(n2, n1));

		List<PetNote> notes = this.noteService.getNotesForPet(1);

		assertEquals(2, notes.size());
		assertEquals(2, notes.get(0).getId());
	}

	@Test
	void tc03_addBlankNote_throwsExceptionAndDoesNotSave() {
		assertThrows(IllegalArgumentException.class, () -> this.noteService.addNote(1, "   "));
		assertThrows(IllegalArgumentException.class, () -> this.noteService.addNote(1, ""));
		assertThrows(IllegalArgumentException.class, () -> this.noteService.addNote(1, null));
		verify(this.noteRepository, never()).save(any(PetNote.class));
	}

	@Test
	void tc04_updateNote_changesContentAndKeepsCreatedAt() {
		LocalDateTime created = LocalDateTime.of(2026, 12, 10, 9, 30);
		PetNote existing = new PetNote();
		existing.setId(5);
		existing.setPetId(1);
		existing.setContent("Старый текст");
		existing.setCreatedAt(created);

		when(this.noteRepository.findByIdAndPetId(5, 1)).thenReturn(Optional.of(existing));
		when(this.noteRepository.save(existing)).thenReturn(existing);

		PetNote updated = this.noteService.updateNote(1, 5, "Новый текст");

		assertEquals("Новый текст", updated.getContent());
		assertEquals(created, updated.getCreatedAt());
		assertEquals(1, updated.getPetId());
	}

	@Test
	void tc05_tc07_deleteForeignNote_throwsException() {
		when(this.noteRepository.findByIdAndPetId(5, 2)).thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class, () -> this.noteService.deleteNote(2, 5));
		verify(this.noteRepository, never()).delete(any(PetNote.class));
	}

	@Test
	void boundary_tooLongNote_throwsException() {
		String tooLong = "a".repeat(PetNoteService.MAX_CONTENT_LENGTH + 1);
		assertThrows(IllegalArgumentException.class, () -> this.noteService.addNote(1, tooLong));
		verify(this.noteRepository, never()).save(any(PetNote.class));
	}

}
