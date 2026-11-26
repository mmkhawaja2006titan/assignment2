package model;

import ij.IJ;
import ij.ImagePlus;

/* Performs find edges using ImageJ. */
public class FindEdgesOperation extends ImageOperation {
    public FindEdgesOperation() {
        super("Find edges", "Highlight edges in the image", 45, false);
    }

    @Override
    public boolean apply(ImagePlus image, double[] values) {
        if (!validInput(image, values)) {
            return false;
        }
        IJ.run(image, "Find Edges", "");
        return true;
    }
}
