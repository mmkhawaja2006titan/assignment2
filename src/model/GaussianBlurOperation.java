package model;

import ij.IJ;
import ij.ImagePlus;

/* Validates sigma and applies the ImageJ gaussian blur command. */
public class GaussianBlurOperation extends ImageOperation {
    public GaussianBlurOperation() {
        super("Gaussian blur", "Smooth the image using sigma", 40, false);
    }

    @Override
    public String[] getParameterNames() {
        return new String[] {"Sigma"};
    }

    @Override
    public String getValues(double[] values) {
        return "sigma=" + values[0];
    }

    @Override
    public boolean apply(ImagePlus image, double[] values) {
        if (!validInput(image, values)) {
            return false;
        }
        double sigma = values[0];
        if (sigma <= 0) {
            System.out.println("Sigma must be greater than zero.");
            return false;
        }
        if (sigma > 100) {
            System.out.println("Sigma must be at most 100 in this program.");
            return false;
        }
        IJ.run(image, "Gaussian Blur...", "sigma=" + sigma);
        return true;
    }
}
