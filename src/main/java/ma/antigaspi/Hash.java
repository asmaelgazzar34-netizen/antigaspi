package ma.antigaspi;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.util.Base64;

public class Hash {
  private static byte[] pbkdf2(String mdp, byte[] sel) {
    try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(mdp.toCharArray(), sel, 100_000, 256)).getEncoded(); }
    catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
  }
  public static String creer(String mdp) {
    byte[] sel = new byte[16]; new SecureRandom().nextBytes(sel);
    var b = Base64.getEncoder(); return b.encodeToString(sel) + ":" + b.encodeToString(pbkdf2(mdp, sel));
  }
  public static boolean verifier(String mdp, String stocke) {
    var p = stocke.split(":"); var d = Base64.getDecoder();
    return MessageDigest.isEqual(d.decode(p[1]), pbkdf2(mdp, d.decode(p[0])));
  }
}