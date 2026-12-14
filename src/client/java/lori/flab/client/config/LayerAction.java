package lori.flab.client.config;

public class LayerAction {
    public String layerName = "";
    public boolean turnOn = true; 

    public LayerAction() {}

    public LayerAction(String layerName, boolean turnOn) {
        this.layerName = layerName;
        this.turnOn = turnOn;
    }
}