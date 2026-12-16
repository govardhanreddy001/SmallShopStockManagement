public class Staff extends User {
    public Staff() { super(1, "Shop Staff"); }

    @Override
    public void showProfile() {
        System.out.println("Logged in as Staff: " + getName());
    }
}
