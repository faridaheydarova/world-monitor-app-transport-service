package farida.world_monitor_transport.api;

import java.util.List;

public final class GeoJson {

    public static final String MEDIA_TYPE = "application/geo+json";

    private GeoJson() {
    }

    public record FeatureCollection<P>(String type, String attribution, List<Feature<P>> features) {

        public static <P> FeatureCollection<P> of(String attribution, List<Feature<P>> features) {
            return new FeatureCollection<>("FeatureCollection", attribution, features);
        }
    }

    public record Feature<P>(String type, Object id, Geometry geometry, P properties) {

        public static <P> Feature<P> of(Object id, Geometry geometry, P properties) {
            return new Feature<>("Feature", id, geometry, properties);
        }
    }

    public record Geometry(String type, Object coordinates) {

        public static Geometry point(double longitude, double latitude) {
            return new Geometry("Point", List.of(longitude, latitude));
        }

        public static Geometry path(List<List<Double>> coordinates) {
            return switch (coordinates.size()) {
                case 0 -> null;
                case 1 -> new Geometry("Point", coordinates.getFirst());
                default -> new Geometry("LineString", coordinates);
            };
        }
    }
}
