package stream.happyhobo.tubearchivistmcp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = { "tubearchivist.token=test-token", "mcp.auth.token=test-mcp-token" })
class TubeArchivistMcpApplicationTests {

	@Test
	void contextLoads() {
	}

}
