import brut.androlib.src.SmaliBuilder;
import brut.directory.ExtFile;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.writer.builder.DexBuilder;
import com.android.tools.smali.dexlib2.writer.io.FileDataStore;
import java.io.File;
import java.util.Set;

public class SmaliAssemble {
    public static void main(String[] args) throws Exception {
        ExtFile dir = new ExtFile(args[0]);
        File out = new File(args[1]);
        int api = args.length > 2 ? Integer.parseInt(args[2]) : 24;
        SmaliBuilder builder = new SmaliBuilder(dir, out, api);
        DexBuilder dex = new DexBuilder(new Opcodes(api, -1));
        Set<String> files = dir.getDirectory().getFiles(true);
        for (String f : files) {
            builder.buildFile(f, dex);
        }
        dex.writeTo(new FileDataStore(out));
        System.out.println("wrote " + out + " (" + out.length() + " bytes, " + files.size() + " smali files)");
    }
}
