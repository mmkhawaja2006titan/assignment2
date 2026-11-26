# Java Image Editor

A console-based image editor built with Java and ImageJ. Images are grouped into customer jobs, with an assigned operator, edit history and total charges.

## Project structure

- `src/app/Main.java` — console menus, user input and job selection.
- `src/model/Job.java` — customer details, job numbers, assigned staff and images.
- `src/model/JobImage.java` — image loading, previews, processing, saving and history.
- `src/model/HistoryRecord.java` — records an applied operation, its parameters, staff member and time.
- `src/model/Staff.java` — abstract parent of `JuniorOperator` and `SeniorOperator`.
- `src/model/ImageOperation.java` — abstract parent of the seven operation classes.
- `lib/ij.jar` — ImageJ library.
- `input_images/` — source images.
- `output_images/` — folder used for processed images.
- `bin/` — compiled classes.

## Operations

Each operation has its own class extending `ImageOperation`.

| Class | Input | Charge | Allowed staff |
| --- | --- | --- | --- |
| `GrayscaleOperation` | None | Rs 20 | Junior and senior |
| `InvertOperation` | None | Rs 15 | Junior and senior |
| `CropOperation` | x, y, width, height | Rs 25 | Junior and senior |
| `GaussianBlurOperation` | Sigma | Rs 40 | Senior |
| `MedianFilterOperation` | Radius | Rs 40 | Senior |
| `SharpenOperation` | None | Rs 50 | Senior |
| `FindEdgesOperation` | None | Rs 45 | Senior |

## How the code works

1. `Main` collects customer details and creates a `Job` with an assigned operator.
2. `JobImage.load()` checks the selected file, opens it through ImageJ and creates a working copy.
3. The user selects an operation. The program checks staff permissions and reads any required parameters.
4. `JobImage.apply()` duplicates the current working image and calls the selected operation’s overridden `apply()` method.
5. If the operation returns success, the copy becomes the working image and a history record is added. If it returns failure, the previous image is kept.
6. Image charges are calculated from history records. The job total is the sum of its image charges.
7. The user saves the results and finishes the job. Finishing requires at least one image and every current result to be saved.

## Image handling

The original image is kept separate from the working image. Previews also use a duplicate, so changes made in a preview window do not affect the stored result.

Input files can be JPG, PNG or TIFF. Loading rejects empty files, files larger than 25 MiB, image stacks and images exceeding 12 million pixels.

Blur and median parameters must be greater than zero and at most 100. Crop coordinates must be whole numbers, with a positive width and height that fit inside the image.

## Saving

Images are saved as PNG or TIFF in an existing folder selected by the user.

Output names follow this format:

`1042_photo_processed.png`

If the filename already exists, a numeric suffix is added. The program reopens the saved file and checks its dimensions and bit depth before marking it as saved.

Applying another operation marks the image as unsaved again. Finished jobs cannot accept new images or processing operations through the job workflow.

Jobs and edit history stay in memory for the current session. Saved image files remain on disk.
