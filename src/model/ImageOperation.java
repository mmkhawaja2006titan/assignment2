package model;

import ij.ImagePlus;

/* Parent class: every operation has a name, description, charge and permission. */
public abstract class ImageOperation {
    private String name;
    private String description;
    private int charge;
    private boolean basic;

    protected ImageOperation(String name, String description, int charge, boolean basic) {
        this.name = name;
        this.description = description;
        this.charge = charge;
        this.basic = basic;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getCharge() {
        return charge;
    }

    public boolean isBasic() {
        return basic;
    }

    /* Most operations need no values. Blur, median and crop override this. */
    public String[] getParameterNames() {
        return new String[0];
    }

    public String getValues(double[] values) {
        return "None";
    }

    /* Common checks inherited by all seven child classes. */
    protected boolean validInput(ImagePlus image, double[] values) {
        if (image == null) {
            System.out.println("Open an image first.");
            return false;
        }
        if (values == null || values.length != getParameterNames().length) {
            System.out.println("Wrong number of values for this operation.");
            return false;
        }
        for (int i = 0; i < values.length; i++) {
            if (!Double.isFinite(values[i])) {
                System.out.println("Enter finite numbers only.");
                return false;
            }
        }
        return true;
    }

    /* Each child supplies its own ImageJ command and extra checks. */
    public abstract boolean apply(ImagePlus image, double[] values);
}
