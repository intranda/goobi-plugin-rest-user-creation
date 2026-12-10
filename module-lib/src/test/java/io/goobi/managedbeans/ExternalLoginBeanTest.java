package io.goobi.managedbeans;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;

import org.apache.commons.configuration.XMLConfiguration;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import de.sub.goobi.config.ConfigPlugins;
import de.sub.goobi.helper.Helper;
import de.sub.goobi.persistence.managers.UserManager;

public class ExternalLoginBeanTest {

    @Test
    public void anAccountNameWithInvalidCharactersDoesNotReachTheDatabase() {
        try (MockedStatic<ConfigPlugins> pluginConfig = mockStatic(ConfigPlugins.class);
                MockedStatic<Helper> helper = mockStatic(Helper.class);
                MockedConstruction<UserManager> userManagers = mockConstruction(UserManager.class)) {
            helper.when(() -> Helper.getTranslation(anyString())).thenReturn("message");
            pluginConfig.when(() -> ConfigPlugins.getPluginConfig(anyString())).thenReturn(new XMLConfiguration());
            ExternalLoginBean bean = new ExternalLoginBean();
            bean.setAccountName("\\' OR 1=1#");

            bean.createAccount();

            assertFalse(bean.isAccountNameValid());
            assertTrue("no user query may run for an invalid account name", userManagers.constructed().isEmpty());
        }
    }
}
