package hadoop.mapreduce.tp1;

import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import java.io.IOException;

// Ligne: date \t temps \t magasin \t produit \t cout \t paiement
public class SalesMapper extends Mapper<Object, Text, Text, DoubleWritable> {
    private Text store = new Text();
    private DoubleWritable cost = new DoubleWritable();

    @Override
    public void map(Object key, Text value, Context context)
            throws IOException, InterruptedException {
        String[] f = value.toString().split("\t");
        if (f.length != 6) return; // ligne invalide
        try {
            store.set(f[2]);
            cost.set(Double.parseDouble(f[4]));
            context.write(store, cost);
        } catch (NumberFormatException e) {
            // ignorer la ligne
        }
    }
}
