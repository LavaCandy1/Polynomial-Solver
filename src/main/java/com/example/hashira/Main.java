package com.example.hashira;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.math3.linear.*;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public record YValue(String base, String value) {}

    public record DataPoint(double x, double y) {}

    public static void main(String[] args) {
        String filePath = "input1.json";
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            JsonNode rootNode = objectMapper.readTree(new File(filePath));

            System.out.println(objectMapper.toString());
            
            int n = rootNode.path("keys").path("n").asInt();
            int k = rootNode.path("keys").path("k").asInt();
            int degree = k - 1;



            List<DataPoint> dataPoints = new ArrayList<>();
            for (int i = 1; i <= n; i++) {
                JsonNode pointNode = rootNode.path(String.valueOf(i));
                YValue yValue = objectMapper.treeToValue(pointNode, YValue.class);
                
                double x = i;
                double y = decodeYValue(yValue);
                dataPoints.add(new DataPoint(x, y));
            }

            double[][] A_data = new double[k][k];
            double[] Y_data = new double[k];

            for (int i = 0; i < k; i++) {
                DataPoint point = dataPoints.get(i);
                for (int j = 0; j < k; j++) {
                    A_data[i][j] = Math.pow(point.x(), degree - j);
                }
                Y_data[i] = point.y();
            }

            RealMatrix A = new Array2DRowRealMatrix(A_data);
            RealVector Y = new ArrayRealVector(Y_data);

            DecompositionSolver solver = new LUDecomposition(A).getSolver();
            RealVector coefficients = solver.solve(Y);


            System.out.println("c = "+ coefficients.getEntry(coefficients.getDimension()-1));


        } catch (IOException e) {
            System.err.println(e.getMessage());
        } catch (Exception e) {
            System.err.println(e.getMessage());
            e.printStackTrace();
        }
    }

    private static double decodeYValue(YValue yValue) {
        BigInteger bigInt = new BigInteger(yValue.value(), Integer.parseInt(yValue.base()));
        return bigInt.doubleValue();
    }
}