/*package com.bmkg.retrofit.model;

public class Location {
    private String code;
    private String name;

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}*/

/*package com.bmkg.retrofit.model;

import androidx.annotation.NonNull;

public class Location {
    private String code;
    private String name;
    private String level;  // Contoh: provinsi, kabupaten, kecamatan, desa
    private String parent; // Kode induk wilayah ini

    // Getter
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getLevel() { return level; }
    public String getParent() { return parent; }

    // PENTING: Override toString() agar Spinner menampilkan Nama Wilayah, bukan alamat memori
    @NonNull
    @Override
    public String toString() {
        return name;
    }
}*/

package com.bmkg.retrofit.model;

public class Location {
    private String code;
    private String name;
    private String level;
    private String parent;

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getLevel() { return level; }
    public String getParent() { return parent; }
}
