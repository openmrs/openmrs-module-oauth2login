package org.openmrs.module.oauth2login.authscheme;

import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.hamcrest.collection.IsEmptyCollection.empty;
import static org.hamcrest.collection.IsIterableContainingInAnyOrder.containsInAnyOrder;
import static org.openmrs.module.oauth2login.authscheme.UserInfo.*;

import java.util.List;
import java.util.Properties;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.openmrs.User;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class UserInfoTest {
	
	private UserInfo userInfo;
	
	private Properties oauth2Props = new Properties();
	
	@Test
	public void getRoleNames_shouldParseAndTrimRoleNamesWhenMappingIsDefined() throws Exception {
		// setup
		oauth2Props.setProperty(PROP_ROLES, "roles");
		userInfo = new UserInfo(oauth2Props, "{\"roles\": [\"Nurse\", \"Doctor\"]}");
		
		// replay
		List<String> roleNames = userInfo.getRoleNames();
		
		// verify
		Assert.assertThat(roleNames, hasSize(2));
		Assert.assertThat(roleNames, containsInAnyOrder("Nurse", "Doctor"));
	}
	
	@Test
	public void getRoleNames_shouldParseToNullWhenMappingIsNotDefined() {
		// setup
		oauth2Props = new Properties();
		userInfo = new UserInfo(oauth2Props, "{\"roles\": [\"Nurse\", \"Doctor\"]}");
		
		// replay
		List<String> roleNames = userInfo.getRoleNames();
		
		// verify
		Assert.assertNull(roleNames);
	}
	
	@Test
	public void getRoleNames_shouldParseToEmptyRoleNamesWhenNoneInUserInfo() {
		// setup
		oauth2Props.setProperty(PROP_ROLES, "roles");
		userInfo = new UserInfo(oauth2Props, "{}");
		
		// replay
		List<String> roleNames = userInfo.getRoleNames();
		
		// verify
		Assert.assertThat(roleNames, empty());
	}

	@Test
	public void allowMissingMappedPropertiesIsFalse_allMappedPropertiesShouldHaveDefaultValues() {
		// setup
		setAllMappingProperties();
		oauth2Props.setProperty(PROP_ALLOW_MISSING_MAPPED_PROPERTIES, "false");

		userInfo = new UserInfo(oauth2Props, "{}");

		// replay
		User user = userInfo.getOpenmrsUser();

		// verify
		assertAllMappedPropertiesHasDefaultValues(user);
	}

	@Test
	public void allowMissingMappedPropertiesIsTrue_allMappedPropertiesShouldHaveDefaultValues() {
		// setup
		setAllMappingProperties();
		oauth2Props.setProperty(PROP_ALLOW_MISSING_MAPPED_PROPERTIES, "true");

		userInfo = new UserInfo(oauth2Props, "{}");

		// replay
		User user = userInfo.getOpenmrsUser();

		// verify
		assertAllMappedPropertiesHasDefaultValues(user);
	}

	private void setAllMappingProperties() {
		oauth2Props.setProperty(PROP_USERNAME, "preferred_username");
		oauth2Props.setProperty(PROP_USERNAME_SERVICE_ACCOUNT, "service_account");
		oauth2Props.setProperty(PROP_SYSTEMID, "system_id");
		oauth2Props.setProperty(PROP_EMAIL, "email");
		oauth2Props.setProperty(PROP_ROLES, "roles");
		oauth2Props.setProperty(PROP_PROVIDER, "provider");
		oauth2Props.setProperty(PROP_GIVEN_NAME, "given_name");
		oauth2Props.setProperty(PROP_MIDDLE_NAME, "middle_name");
		oauth2Props.setProperty(PROP_FAMILY_NAME, "family_name");
		oauth2Props.setProperty(PROP_GENDER, "gender");
	}

	private void assertAllMappedPropertiesHasDefaultValues(User user) {
		Assert.assertNull(user.getUsername());
		Assert.assertNull(user.getEmail());
		Assert.assertNull(user.getSystemId());
		Assert.assertNull(user.getRoles());
		Assert.assertNull(user.getGivenName());
		Assert.assertNull(user.getFamilyName());
		Assert.assertNull(user.getPerson().getMiddleName());
		Assert.assertNull(user.getPerson().getGender());

		Assert.assertNull(userInfo.getUsername());

		Assert.assertNotNull(userInfo.getRoleNames());
		Assert.assertEquals(0, userInfo.getRoleNames().size());
		;

		Assert.assertNull(userInfo.getString(UserInfo.PROP_PROVIDER));
		Assert.assertNull(userInfo.getString(UserInfo.PROP_USERNAME_SERVICE_ACCOUNT));
	}
}
