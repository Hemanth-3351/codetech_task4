// Main.java

import org.apache.mahout.cf.taste.impl.model.GenericBooleanPrefDataModel;
import org.apache.mahout.cf.taste.impl.model.GenericDataModel;
import org.apache.mahout.cf.taste.impl.model.GenericPreference;
import org.apache.mahout.cf.taste.impl.model.MemoryIDMigrator;
import org.apache.mahout.cf.taste.impl.neighborhood.ThresholdUserNeighborhood;
import org.apache.mahout.cf.taste.impl.recommender.GenericUserBasedRecommender;
import org.apache.mahout.cf.taste.impl.similarity.PearsonCorrelationSimilarity;
import org.apache.mahout.cf.taste.model.DataModel;
import org.apache.mahout.cf.taste.recommender.RecommendedItem;
import org.apache.mahout.cf.taste.recommender.Recommender;
import org.apache.mahout.cf.taste.similarity.UserSimilarity;
import org.apache.mahout.cf.taste.common.TasteException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.Random;

public class MahoutRecommender {

    // Helper method to generate sample data for demonstration
    private static void generateSampleData(String filename) throws IOException {
        try (FileWriter writer = new FileWriter(new File(filename))) {
            // Data format: userID,itemID,preferenceValue
            // preferenceValue is a rating from 1 to 5.
            writer.write("1,101,5.0\n");
            writer.write("1,102,3.0\n");
            writer.write("1,103,2.5\n");
            writer.write("2,101,2.0\n");
            writer.write("2,102,2.5\n");
            writer.write("2,103,5.0\n");
            writer.write("2,104,2.0\n");
            writer.write("3,101,2.0\n");
            writer.write("3,104,4.0\n");
            writer.write("3,105,4.5\n");
            writer.write("4,102,5.0\n");
            writer.write("4,103,3.0\n");
            writer.write("4,104,4.5\n");
            writer.write("4,105,3.5\n");
            writer.write("5,101,3.0\n");
            writer.write("5,102,4.0\n");
            writer.write("5,103,4.0\n");
            writer.write("5,104,3.0\n");
            writer.write("5,105,4.0\n");
        }
        System.out.println("Sample data file '" + filename + "' created successfully.");
    }

    public static void main(String[] args) {
        try {
            // 1. Create a sample data file
            String dataFile = "ratings.csv";
            generateSampleData(dataFile);
            
            // 2. Create a DataModel from the file. Mahout expects the format: userID,itemID,preference.
            // Using FileDataModel is common for local testing.
            DataModel model = new org.apache.mahout.cf.taste.impl.model.file.FileDataModel(new File(dataFile));

            // 3. Create a UserSimilarity object. This measures how similar two users are.
            // PearsonCorrelationSimilarity is a common choice.
            UserSimilarity similarity = new PearsonCorrelationSimilarity(model);

            // 4. Create a UserNeighborhood object. This defines the set of "neighbors"
            // for a given user. Here, we use a neighborhood of all users with
            // a similarity score above a certain threshold (e.g., 0.1).
            org.apache.mahout.cf.taste.neighborhood.UserNeighborhood neighborhood = new ThresholdUserNeighborhood(0.1, similarity, model);
            
            // 5. Create a Recommender object. This combines the DataModel, UserSimilarity,
            // and UserNeighborhood to produce recommendations.
            Recommender recommender = new GenericUserBasedRecommender(model, neighborhood, similarity);

            // 6. Generate and print recommendations for a specific user.
            long userIdToRecommend = 2; // Let's find recommendations for User 2.
            int numberOfRecommendations = 3; // We want 3 recommendations.

            System.out.println("\nGenerating " + numberOfRecommendations + " recommendations for User " + userIdToRecommend + "...");
            
            // The recommend() method returns a list of RecommendedItem objects.
            List<RecommendedItem> recommendations = recommender.recommend(userIdToRecommend, numberOfRecommendations);
            
            if (recommendations.isEmpty()) {
                System.out.println("No recommendations found for User " + userIdToRecommend);
            } else {
                for (RecommendedItem recommendation : recommendations) {
                    System.out.println("  - Recommended Item ID: " + recommendation.getItemID() + ", Estimated Preference: " + recommendation.getValue());
                }
            }

        } catch (IOException | TasteException e) {
            System.err.println("An error occurred during the recommendation process:");
            e.printStackTrace();
        }
    }
}
