package com.agileoracles.leave_portal_app;

import com.oracle.bmc.objectstorage.ObjectStorage;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
		"oci.bucket-name=test-bucket",
		"oci.config-file=test-config",
		"oci.profile=DEFAULT",
		"spring.security.oauth2.client.registration.google.client-id=test-client-id",
		"spring.security.oauth2.client.registration.google.client-secret=test-client-secret"
})
class LeavePortalAppApplicationTests {

	@MockitoBean
	private ObjectStorage objectStorage;

	@Test
	void contextLoads() {
	}
}