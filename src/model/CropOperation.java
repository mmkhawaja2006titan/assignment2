package model;

import ij.IJ;
import ij.ImagePlus;
import ij.gui.Roi;

/* Checks a rectangle and crops with ImageJ's Roi and Crop command. */
public class CropOperation extends ImageOperation {
    public CropOperation() {
        super("Crop", "Keep a rectangle inside the image", 25, true);
    }

    @Override
    public String[] getParameterNames() {
        return new String[] {"x", "y", "Width", "Height"};
    }

    @Override
    public String getValues(double[] values) {
        return "x=" + (int) values[0] + ", y=" + (int) values[1]
            + ", width=" + (int) values[2] + ", height=" + (int) values[3];
    }

    @Override
    public boolean apply(ImagePlus image, double[] values) {
        if (!validInput(image, values)) {
            return false;
        }
        for (int i = 0; i < values.length; i++) {
            if (values[i] < 0 || values[i] > Integer.MAX_VALUE) {
                System.out.println("Crop values must be non-negative whole numbers.");
                return false;
            }
            if (values[i] != (int) values[i]) {
                System.out.println("Crop values must be whole numbers, not decimals.");
                return false;
            }
        }
        int x = (int) values[0];
        int y = (int) values[1];
        int width = (int) values[2];
        int height = (int) values[3];

        if (width <= 0 || height <= 0
                || x >= image.getWidth() || y >= image.getHeight()
                || width > image.getWidth() - x
                || height > image.getHeight() - y) {
            System.out.println("The crop rectangle must fit inside the image.");
            return false;
        }

        image.setRoi(new Roi(x, y, width, height));
        IJ.run(image, "Crop", "");
        image.deleteRoi();
        return image.getWidth() == width && image.getHeight() == height;
    }
}
