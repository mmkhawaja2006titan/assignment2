package model;

import ij.IJ;
import ij.ImagePlus;

/* Validates radius and applies the ImageJ median filter command. */
public class MedianFilterOperation extends ImageOperation {
    public MedianFilterOperation() {
        super("Median filter", "Reduce noise using a radius", 40, false);
    }

    @Override
    public String[] getParameterNames() {
        return new String[] {"Radius"};
    }

    @Override
    public String getValues(double[] values) {
        return "radius=" + values[0];
    }

    @Override
    public boolean apply(ImagePlus image, double[] values) {
        if (!validInput(image, values)) {
            return false;
        }
        double radius = values[0];
        if (radius <= 0) {
            System.out.println("Radius must be greater than zero.");
            return false;
        }
        if (radius > 100) {
            System.out.println("Radius must be at most 100 in this program.");
            return false;
        }
        IJ.run(image, "Median...", "radius=" + radius);
        return true;
    }
}
