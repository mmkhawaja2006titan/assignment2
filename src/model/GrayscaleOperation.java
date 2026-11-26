package model;

import ij.IJ;
import ij.ImagePlus;

/* Performs grayscale using ImageJ. */
public class GrayscaleOperation extends ImageOperation {
    public GrayscaleOperation() {
        super("Grayscale", "Convert to 8-bit grayscale", 20, true);
    }

    @Override
    public boolean apply(ImagePlus image, double[] values) {
        if (!validInput(image, values)) {
            return false;
        }
        IJ.run(image, "8-bit", "");
        if (image.getBitDepth() != 8) {
            System.out.println("Grayscale conversion failed.");
            return false;
        }
        return true;
    }
}
