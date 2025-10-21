package WestmeathEPA.Pocket_Play;

import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import io.jsonwebtoken.SignatureAlgorithm; // Make sure to import this

public class KeyGenerator {
    public static void main(String[] args) {
        Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256); // Using HS256 for a symmetric key
        String secretString = Encoders.BASE64.encode(key.getEncoded());
        System.out.println("Your JWT Secret Key: " + secretString);
    }
}