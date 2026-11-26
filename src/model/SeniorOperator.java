package model;

/* Senior staff may perform every supported operation. */
public class SeniorOperator extends Staff {
    public SeniorOperator(String id, String name) { super(id, name); }

    @Override
    public String getRole() { return "Senior operator"; }

    @Override
    public boolean canUse(ImageOperation operation) { return operation != null; }
}
