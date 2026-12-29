package local.pocket.orange;

import java.io.IOException;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;

final class Updates {
    private static final String RELEASES="https://github.com/HyperXcess/pocket-orange/releases/";
    static final String TAG=RELEASES+"tag/";
    static boolean due(long last,long now){
        return last==0 || now<last || now-last>=86400000L;
    }
    private static String[] parts(String version) throws IOException {
        if(version==null || !version.matches("v[0-9]{1,9}([.][0-9]{1,9}){2}"))
            throw new IOException("Unexpected version");
        return version.substring(1).split("[.]");
    }
    static boolean newer(String latest,String installed) throws IOException {
        String[] a=parts(latest), b=parts(installed);
        for(int i=0;i<3;i++){
            int diff=Integer.parseInt(a[i])-Integer.parseInt(b[i]);
            if(diff!=0)return diff>0;
        }
        return false;
    }
    static String readTag(int status,String location) throws IOException {
        if(status!=302 || location==null || !location.startsWith(TAG))
            throw new IOException("Unexpected release redirect");
        String tag=location.substring(TAG.length());
        parts(tag);
        return tag;
    }
    static String latest() throws IOException {
        // GitHub redirects /latest to the stable release. Only read its headers.
        HttpsURLConnection c=(HttpsURLConnection)new URL(RELEASES+"latest").openConnection();
        try{
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setConnectTimeout(5000);
            c.setReadTimeout(5000);
            c.setRequestMethod("HEAD");
            c.setRequestProperty("User-Agent","PocketOrange");
            return readTag(c.getResponseCode(),c.getHeaderField("Location"));
        }finally{c.disconnect();}
    }
}
