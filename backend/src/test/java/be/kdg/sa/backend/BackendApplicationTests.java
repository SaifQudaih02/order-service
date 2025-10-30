package be.kdg.sa.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "stripe.api.key=sk_test_dummy_for_tests",
    "stripe.public.key=pk_test_dummy_for_tests"
})
class BackendApplicationTests {

    @Test
    void contextLoads() {
    }

}
