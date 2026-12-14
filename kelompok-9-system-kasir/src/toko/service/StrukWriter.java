package toko.service;

import java.io.FileWriter;
import java.io.IOException;

public class StrukWriter {

    public void simpanKeFile(String struk, String path) throws IOException {
        try (FileWriter fw = new FileWriter(path, true)) {
            fw.write(struk);
        }
    }
}
