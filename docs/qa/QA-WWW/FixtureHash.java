import org.springframework.security.crypto.bcrypt.BCrypt;

class FixtureHash {
    public static void main(String[] args) {
        System.out.println(BCrypt.hashpw(System.getenv("QA_WWW_PASSWORD"), BCrypt.gensalt()));
    }
}
