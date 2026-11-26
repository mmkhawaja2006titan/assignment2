package model;

import ij.IJ;
import ij.ImagePlus;
import ij.process.ImageProcessor;
import java.io.File;
import java.util.ArrayList;

/* Owns one original image, its working copy and the history of successful edits. */
public class JobImage {
    private String fileName;
    private ImagePlus original;
    private ImagePlus working;
    private ImagePlus preview;
    private ArrayList<HistoryRecord> history;
    private boolean saved;
    private String savedPath;

    private JobImage(String fileName, ImagePlus original) {
        this.fileName = fileName;
        this.original = original;
        working = original.duplicate();
        history = new ArrayList<HistoryRecord>();
        saved = false;
        savedPath = "";
    }

    /* A failed load returns null, so Job does not add an invalid image. */
    public static JobImage load(String path) {
        if (path == null || path.trim().isEmpty()) {
            System.out.println("No file path was given.");
            return null;
        }
        File file = new File(path.trim());
        if (!file.exists() || !file.isFile() || !file.canRead()) {
            System.out.println("The file is missing or unreadable.");
            return null;
        }
        if (file.length() == 0 || file.length() > 25 * 1024 * 1024) {
            System.out.println("Use a non-empty file no larger than 25 MiB.");
            return null;
        }
        String name = file.getName().toLowerCase();
        if (!name.endsWith(".jpg") && !name.endsWith(".jpeg")
                && !name.endsWith(".png") && !name.endsWith(".tif")
                && !name.endsWith(".tiff")) {
            System.out.println("Choose a JPG, PNG or TIFF image.");
            return null;
        }

        IJ.redirectErrorMessages();
        ImagePlus image = IJ.openImage(file.getAbsolutePath());
        if (image == null) {
            System.out.println("Cannot open this image. It may be damaged.");
            return null;
        }
        if (image.getStackSize() != 1
                || (long) image.getWidth() * image.getHeight() > 12000000) {
            System.out.println("Use one image of at most 12 million pixels.");
            image.flush();
            return null;
        }
        return new JobImage(file.getName(), image);
    }

    public String getFileName() {
        return fileName;
    }

    public int getWidth() {
        return working.getWidth();
    }

    public int getHeight() {
        return working.getHeight();
    }

    public int getBitDepth() {
        return working.getBitDepth();
    }

    public int getHistoryCount() {
        return history.size();
    }

    public boolean isSaved() {
        return saved;
    }

    public String getSavedPath() {
        return savedPath;
    }

    /* Uses the image information and pixel-reading methods from the table. */
    public void printInfo() {
        System.out.println("File: " + fileName);
        System.out.println("Width: " + working.getWidth());
        System.out.println("Height: " + working.getHeight());
        System.out.println("Bit depth: " + working.getBitDepth());
        ImageProcessor processor = working.getProcessor();
        int pixel = processor.getPixel(0, 0);
        System.out.println("Raw pixel value at (0, 0): " + pixel);
        System.out.println("Current image saved: " + saved);
    }

    /* Display a copy so closing or editing the preview cannot damage our working image. */
    public void show() {
        closePreview();
        preview = working.duplicate();
        preview.setTitle(fileName + " - preview");
        preview.show();
    }

    public void closePreview() {
        if (preview != null) {
            preview.changes = false;
            preview.close();
            preview = null;
        }
    }

    /* The same parent-type call runs the selected child's overridden method. */
    public boolean apply(ImageOperation operation, Staff staff, double[] values) {
        if (operation == null || staff == null || !staff.canUse(operation)) {
            System.out.println("Operation refused for this staff member.");
            return false;
        }
        ImagePlus copy = working.duplicate();
        copy.deleteRoi();
        boolean success = operation.apply(copy, values);
        if (!success) {
            copy.flush();
            return false;
        }
        closePreview();
        working.flush();
        working = copy;
        saved = false;
        HistoryRecord record = new HistoryRecord(operation, operation.getValues(values), staff);
        history.add(record);
        System.out.println(operation.getName() + " applied. Charge: Rs " + operation.getCharge());
        return true;
    }

    public void displayHistory() {
        if (history.isEmpty()) {
            System.out.println("No operations have been applied.");
        }
        for (int i = 0; i < history.size(); i++) {
            history.get(i).display();
        }
    }

    public int getTotalCharge() {
        int total = 0;
        for (int i = 0; i < history.size(); i++) {
            total = total + history.get(i).getCharge();
        }
        return total;
    }

    /* Overloading: a two-argument call saves PNG by default. */
    public boolean save(int jobNumber, String folderPath) {
        return save(jobNumber, folderPath, "PNG");
    }

    /* IJ.saveAs writes the file; reopening checks that saving actually worked. */
    public boolean save(int jobNumber, String folderPath, String format) {
        if (jobNumber <= 0 || folderPath == null || folderPath.trim().isEmpty()) {
            System.out.println("Enter a valid job number and output folder.");
            return false;
        }
        if (format == null) {
            System.out.println("Choose PNG or TIFF.");
            return false;
        }
        String extension;
        String imageFormat;
        if (format.trim().equalsIgnoreCase("PNG")) {
            extension = ".png";
            imageFormat = "PNG";
        } else if (format.trim().equalsIgnoreCase("TIFF")) {
            extension = ".tif";
            imageFormat = "TIFF";
        } else {
            System.out.println("Choose PNG or TIFF.");
            return false;
        }
        if (imageFormat.equals("PNG") && working.getBitDepth() == 32) {
            System.out.println("Save 32-bit images as TIFF, or convert to grayscale first.");
            return false;
        }
        File folder = new File(folderPath.trim());
        if (!folder.exists() || !folder.isDirectory() || !folder.canWrite()) {
            System.out.println("The output folder does not exist or is not writable.");
            return false;
        }
        String baseName = fileName;
        int dot = fileName.lastIndexOf('.');
        if (dot > 0) {
            baseName = fileName.substring(0, dot);
        }
        String name = jobNumber + "_" + baseName + "_processed";
        File output = new File(folder, name + extension);
        int number = 2;
        while (output.exists()) {
            output = new File(folder, name + "_" + number + extension);
            number++;
        }

        IJ.redirectErrorMessages();
        IJ.saveAs(working, imageFormat, output.getAbsolutePath());
        if (!output.exists() || output.length() == 0) {
            System.out.println("The image could not be saved.");
            return false;
        }
        IJ.redirectErrorMessages();
        ImagePlus check = IJ.openImage(output.getAbsolutePath());
        if (check == null) {
            System.out.println("The output file was written but could not be reopened.");
            return false;
        }
        boolean correct = check.getWidth() == working.getWidth()
            && check.getHeight() == working.getHeight()
            && check.getBitDepth() == working.getBitDepth();
        check.flush();
        if (!correct) {
            System.out.println("The saved image has unexpected dimensions or bit depth.");
            return false;
        }
        saved = true;
        savedPath = output.getAbsolutePath();
        System.out.println("Saved and reopened successfully: " + savedPath);
        return true;
    }
}
