# Перечень изменений (CHANGES)

## Добавленные файлы
- `src/main/java/org/springframework/samples/petclinic/note/PetNote.java` — JPA-сущность таблицы `pet_notes`.
- `src/main/java/org/springframework/samples/petclinic/note/PetNoteRepository.java` — репозиторий с сортировкой от новых к старым и проверкой `petId`.
- `src/main/java/org/springframework/samples/petclinic/note/PetNoteService.java` — бизнес-логика, валидация и изоляция заметок.
- `src/main/java/org/springframework/samples/petclinic/note/PetNoteController.java` — обработка HTTP-запросов создания, редактирования и удаления.
- `src/test/java/org/springframework/samples/petclinic/note/PetNoteServiceTest.java` — модульные тесты JUnit 5 и Mockito.
- `README.md`, `TASK.md`, `BASELINE.md`, `tests/TESTING.md`, `test-data/sample-notes.json`, `docs/CHANGES.md` — документация репозитория.

## Изменённые файлы
- `src/main/resources/db/h2/schema.sql` — добавлена таблица `pet_notes` с внешним ключом на `pets(id)`.
- `src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java` — загрузка карты заметок `petNotesMap` в методе `showOwner`.
- `src/main/resources/templates/owners/ownerDetails.html` — форма, список заметок (от новых к старым), встроенное редактирование и удаление с подтверждением.
- `src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerTests.java` — добавлен мок-бин `PetNoteService`.
