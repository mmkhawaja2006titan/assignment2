package model;

/* Junior staff may perform only operations marked as basic. */
public class JuniorOperator extends Staff {
    public JuniorOperator(String id, String name) { super(id, name); }

    @Override
    public String getRole() { return "Junior operator"; }

    @Override
    public boolean canUse(ImageOperation operation) {
        return operation != null && operation.isBasic();
    }
}
