import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class SpaceportTransitNetwork {

    double shuttleSpeed;
    final double walkSpeed = 1000 / 6.0;

    Station start, end;
    List<ShuttleCorridor> corridors;

    String content;

    int getInt(String v) {
        Pattern p = Pattern.compile(v + "\\s*=\\s*([0-9]+)");
        Matcher m = p.matcher(content);
        m.find();

        return Integer.parseInt(m.group(1));
    }

    double getDouble(String v) {
        // TODO: Regex for double

        Pattern p = Pattern.compile(v + "\\s*=\\s*([0-9]+(?:\\.[0-9]+)?)");
        Matcher m = p.matcher(content);

        if (m.find()) return Double.parseDouble(m.group(1));

        return 0.0;
    }

    Point getPoint(String v) {
        // TODO: Regex for point (x,y)

        Pattern p = Pattern.compile(v + "\\s*=\\s*\\(\\s*([0-9]+)\\s*,\\s*([0-9]+)\\s*\\)");
        Matcher m = p.matcher(content);

        if (m.find()) {
            return new Point(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)));
        }

        return null;
    }

    List<ShuttleCorridor> parseCorridors() {
        List<ShuttleCorridor> list = new ArrayList<>();
        // TODO: Parse corridor names and stations

        int numCorridors = getInt("num_shuttle_corridors");

        Pattern namePattern = Pattern.compile("corridor_name\\s*=\\s*\"([^\"]+)\"");
        Pattern stationsPattern = Pattern.compile("corridor_stations\\s*=\\s*((?:\\s*\\(\\s*[0-9]+\\s*,\\s*[0-9]+\\s*\\)\\s*)+)");

        Matcher nameMatcher = namePattern.matcher(content);
        Matcher stationsMatcher = stationsPattern.matcher(content);

        while (nameMatcher.find() && stationsMatcher.find()) {
            String name = nameMatcher.group(1);
            String stationsStr = stationsMatcher.group(1);

            List<Station> stations = new ArrayList<>();
            Pattern pointPattern = Pattern.compile("\\(\\s*([0-9]+)\\s*,\\s*([0-9]+)\\s*\\)");
            Matcher ptMatcher = pointPattern.matcher(stationsStr);

            int stIdx = 1;

            while (ptMatcher.find()) {
                Point pt = new Point(Integer.parseInt(ptMatcher.group(1)), Integer.parseInt(ptMatcher.group(2)));
                stations.add(new Station(pt, name + " Station " + stIdx));
                stIdx++;
            }

            list.add(new ShuttleCorridor(name, stations));
        }

        return list;
    }

    void readInput(String f) {
        // TODO: Read file and initialize variables

        try {
            content = new String(Files.readAllBytes(Paths.get(f)));
            shuttleSpeed = getDouble("average_shuttle_speed") * 1000 / 60.0; // km/h -> m/dk

            Point sp = getPoint("origin_point");
            Point ep = getPoint("destination_point");

            start = new Station(sp, "Origin Point");
            end = new Station(ep, "Destination Point");
            corridors = parseCorridors();

        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}