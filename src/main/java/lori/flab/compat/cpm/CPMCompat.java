package lori.flab.compat.cpm;

import com.tom.cpm.api.ICPMPlugin;
import com.tom.cpm.api.IClientAPI;
import com.tom.cpm.api.ICommonAPI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CPMCompat implements ICPMPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("FLAB-CPM");

    private static IClientAPI clientApi;
    private static ICommonAPI commonApi;

    @Override
    public void initClient(IClientAPI api) {
        clientApi = api;
        LOGGER.info("Integração client-side com Customizable Player Models inicializada.");
    }

    @Override
    public void initCommon(ICommonAPI api) {
        commonApi = api;
        LOGGER.info("Integração common com Customizable Player Models inicializada.");
    }

    @Override
    public String getOwnerModId() {
        return "flab"; 
    }

    public static boolean isLoaded() {
        return clientApi != null || commonApi != null;
    }

    public static IClientAPI getClientApi() {
        return clientApi;
    }

    public static ICommonAPI getCommonApi() {
        return commonApi;
    }

    public static void setLayerActive(String layerName, boolean active) {
        if (clientApi == null || layerName == null || layerName.isBlank()) return;
        clientApi.playAnimation(layerName, active ? 1 : 0);
    }
}