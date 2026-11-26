package model;

import ij.IJ;
import ij.ImagePlus;

/* Performs invert using ImageJ. */
public class InvertOperation extends ImageOperation {
    public InvertOperation() {
        super("Invert", "Reverse pixel intensities", 15, true);
    }

    @Override
    public boolean apply(ImagePlus image, double[] values) {
        if (!validInput(image, values)) {
            return false;
        }
        IJ.run(image, "Invert", "");
        return true;
    }
}
