package model;

import ij.IJ;
import ij.ImagePlus;

/* Performs sharpen using ImageJ. */
public class SharpenOperation extends ImageOperation {
    public SharpenOperation() {
        super("Sharpen", "Make details clearer", 50, false);
    }

    @Override
    public boolean apply(ImagePlus image, double[] values) {
        if (!validInput(image, values)) {
            return false;
        }
        IJ.run(image, "Sharpen", "");
        return true;
    }
}
