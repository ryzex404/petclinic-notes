package org.springframework.samples.petclinic.note;

import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PetNoteController {

	private final PetNoteService noteService;

	private final OwnerRepository owners;

	public PetNoteController(PetNoteService noteService, OwnerRepository owners) {
		this.noteService = noteService;
		this.owners = owners;
	}

	@PostMapping("/owners/{ownerId}/pets/{petId}/notes")
	public String addNote(@PathVariable("ownerId") int ownerId, @PathVariable("petId") int petId,
			@RequestParam(name = "content", defaultValue = "") String content, RedirectAttributes redirectAttributes) {
		try {
			requirePet(ownerId, petId);
			this.noteService.addNote(petId, content);
			redirectAttributes.addFlashAttribute("noteMessage", "Заметка добавлена.");
		}
		catch (IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("noteError", ex.getMessage());
		}
		return "redirect:/owners/" + ownerId;
	}

	@PostMapping("/owners/{ownerId}/pets/{petId}/notes/{noteId}/edit")
	public String editNote(@PathVariable("ownerId") int ownerId, @PathVariable("petId") int petId,
			@PathVariable("noteId") int noteId, @RequestParam(name = "content", defaultValue = "") String content,
			RedirectAttributes redirectAttributes) {
		try {
			requirePet(ownerId, petId);
			this.noteService.updateNote(petId, noteId, content);
			redirectAttributes.addFlashAttribute("noteMessage", "Заметка обновлена.");
		}
		catch (IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("noteError", ex.getMessage());
		}
		return "redirect:/owners/" + ownerId;
	}

	@PostMapping("/owners/{ownerId}/pets/{petId}/notes/{noteId}/delete")
	public String deleteNote(@PathVariable("ownerId") int ownerId, @PathVariable("petId") int petId,
			@PathVariable("noteId") int noteId, RedirectAttributes redirectAttributes) {
		try {
			requirePet(ownerId, petId);
			this.noteService.deleteNote(petId, noteId);
			redirectAttributes.addFlashAttribute("noteMessage", "Заметка удалена.");
		}
		catch (IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("noteError", ex.getMessage());
		}
		return "redirect:/owners/" + ownerId;
	}

	private void requirePet(int ownerId, int petId) {
		Owner owner = this.owners.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Владелец с id=" + ownerId + " не найден."));
		if (owner.getPet(petId) == null) {
			throw new IllegalArgumentException(
					"Питомец с id=" + petId + " не принадлежит владельцу id=" + ownerId + ".");
		}
	}

}
