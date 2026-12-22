package farida.world_monitor_transport.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public record BoundingBox(double minLon, double minLat, double maxLon, double maxLat) {

    public static final BoundingBox WORLD = new BoundingBox(-180, -90, 180, 90);

    public static BoundingBox parse(String text) {
        if (text == null || text.isBlank()) {
            return WORLD;
        }
        String[] parts = text.split(",", -1);
        if (parts.length != 4) {
            throw invalid();
        }
        double[] v = new double[4];
        for (int i = 0; i < 4; i++) {
            try {
                v[i] = Double.parseDouble(parts[i].trim());
            } catch (NumberFormatException e) {
                throw invalid();
            }
        }
        boolean valid = v[0] >= -180 && v[2] <= 180 && v[1] >= -90 && v[3] <= 90 && v[0] < v[2] && v[1] < v[3];
        if (!valid) {
            throw invalid();
        }
        return new BoundingBox(v[0], v[1], v[2], v[3]);
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "bbox must be minLon,minLat,maxLon,maxLat in degrees, with min smaller than max");
    }
}
