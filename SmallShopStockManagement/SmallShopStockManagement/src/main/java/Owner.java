public class Owner extends User {
    public Owner() { super(0, "Shop Owner"); }

    @Override
    public void showProfile() {
        System.out.println("Logged in as Owner: " + getName());
    }
}
