package dev.groundnote;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles({"demo", "local"})
class GroundNoteApplicationTests {

    @Test
    void contextLoads() {
    }
}
