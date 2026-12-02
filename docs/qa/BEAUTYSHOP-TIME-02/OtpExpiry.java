import com.beautyshop.service.EmailVerification_Service;
import com.beautyshop.service.Email_Service;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

class OtpExpiry {
    public static void main(String[] args) {
        var factory = new LettuceConnectionFactory("127.0.0.1", 56362);
        factory.afterPropertiesSet();
        try {
            var redis = new StringRedisTemplate(factory);
            var mail = Mockito.mock(Email_Service.class);
            var otp = new EmailVerification_Service(redis, mail);
            var recipient = UUID.randomUUID() + "@example.invalid";
            String challenge = otp.guiOTP(recipient,"register");
            String key = "beautyshop:otp:challenge:" + challenge;
            long ttl = redis.getExpire(key,TimeUnit.SECONDS);
            if (ttl < 295 || ttl > 300) throw new AssertionError("Unexpected TTL");
            var code = ArgumentCaptor.forClass(String.class);
            Mockito.verify(mail).guiMaOTP(Mockito.eq(recipient),code.capture());
            redis.expire(key,Duration.ZERO);
            if (otp.xacThucOTP(challenge,code.getValue())) throw new AssertionError("Accepted expired code");
            System.out.println("PASS Redis TTL " + ttl + "s; expired OTP rejected");
        } finally { factory.destroy(); }
    }
}
