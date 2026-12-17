package org.springframework.samples.petclinic.note;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PetNoteRepository extends JpaRepository<PetNote, Integer> {

	List<PetNote> findByPetIdOrderByCreatedAtDescIdDesc(Integer petId);

	Optional<PetNote> findByIdAndPetId(Integer id, Integer petId);

}
