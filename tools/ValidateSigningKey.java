import java.io.File;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.util.Arrays;

/** Validate the same credentials Gradle will use, without logging the secrets. */
class ValidateSigningKey {
    public static void main(String[] args) throws Exception {
        char[] storePassword = System.getenv("KEYSTORE_PASSWORD").toCharArray();
        char[] keyPassword = System.getenv("KEY_PASSWORD").toCharArray();
        try {
            KeyStore store = KeyStore.getInstance(new File(args[0]), storePassword);
            String alias = System.getenv("KEY_ALIAS");
            if (!(store.getKey(alias, keyPassword) instanceof PrivateKey) || store.getCertificate(alias) == null) {
                throw new IllegalArgumentException("Private key or certificate missing");
            }
        } finally {
            Arrays.fill(storePassword, '\0');
            Arrays.fill(keyPassword, '\0');
        }
    }
}
