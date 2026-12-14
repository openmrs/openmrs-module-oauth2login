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
	public void getOpenmrsUser_missingMappedPropertiesShouldBeNull() {
		// setup
		oauth2Props.setProperty(PROP_USERNAME, "preferred_username");
		oauth2Props.setProperty(PROP_EMAIL, "email");
		oauth2Props.setProperty(PROP_ROLES, "roles");
		oauth2Props.setProperty(PROP_PROVIDER, "provider");
		oauth2Props.setProperty(PROP_GIVEN_NAME, "given_name");

		userInfo = new UserInfo(oauth2Props, "{}");

		// replay
		User user = userInfo.getOpenmrsUser();

		// verify
		Assert.assertNull(user.getUsername());
		Assert.assertNull(user.getEmail());
		Assert.assertNull(user.getRoles());
		Assert.assertNull(user.getGivenName());

		Assert.assertNull(userInfo.getString(UserInfo.PROP_PROVIDER));
	}
}
