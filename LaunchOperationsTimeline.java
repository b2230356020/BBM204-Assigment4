import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.File;
import java.util.*;

public class LaunchOperationsTimeline {

    public List<LaunchPlan> readXML(String file) {
        List<LaunchPlan> list = new ArrayList<>();
        // TODO: Parse XML and populate launch plans

        try {
            File xmlFile = new File(file);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            NodeList planList = doc.getElementsByTagName("LaunchPlan");

            for (int i = 0; i < planList.getLength(); i++) {
                Node planNode = planList.item(i);

                if (planNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element planElement = (Element) planNode;
                    String planName = planElement.getElementsByTagName("PlanName").item(0).getTextContent().trim();

                    List<Operation> operations = new ArrayList<>();
                    NodeList opList = planElement.getElementsByTagName("Operation");

                    for (int j = 0; j < opList.getLength(); j++) {
                        Element opElement = (Element) opList.item(j);
                        int code = Integer.parseInt(opElement.getElementsByTagName("Code").item(0).getTextContent().trim());
                        String label = opElement.getElementsByTagName("Label").item(0).getTextContent().trim();
                        int time = Integer.parseInt(opElement.getElementsByTagName("ExecutionTime").item(0).getTextContent().trim());

                        List<Integer> prereqs = new ArrayList<>();
                        NodeList reqList = opElement.getElementsByTagName("RequiresOperation");

                        for (int k = 0; k < reqList.getLength(); k++) {
                            prereqs.add(Integer.parseInt(reqList.item(k).getTextContent().trim()));
                        }

                        operations.add(new Operation(code, label, time, prereqs));
                    }

                    list.add(new LaunchPlan(planName, operations));
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void printTimeline(List<LaunchPlan> plans) {
        // TODO: Iterate and print each plan

        for (LaunchPlan plan : plans) {
            plan.print();
        }
    }
}