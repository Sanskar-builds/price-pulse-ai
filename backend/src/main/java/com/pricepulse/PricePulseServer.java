package com.pricepulse;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class PricePulseServer {
  record Product(String sku,String name,String category,int pack,String unit,double cost,double price,int stock,List<Integer> sales,List<Double> history,List<String> months) {}
  record Competitor(String name,String title,int pack,String unit,double price,boolean stock,String date) {}
  static Path root;
  static List<Product> products = new ArrayList<>(); static List<Competitor> competitors = new ArrayList<>();
  static final Map<String,String> groups=Map.of("GL001","turmeric","GL002","jaggery","GL003","groundnut","GL004","moong","GL005","honey","GL006","rice","GL007","ghee","GL008","oats");
  public static void main(String[] args) throws Exception {
    root=Path.of(args.length>0?args[0]:".").toAbsolutePath().normalize(); reload();
    int port=Integer.parseInt(System.getenv().getOrDefault("PRICEPULSE_JAVA_PORT","8080")); HttpServer server=HttpServer.create(new InetSocketAddress("0.0.0.0",port),0);
    server.createContext("/api/products/search",PricePulseServer::search); server.createContext("/api/health",e->send(e,200,"{\"status\":\"ok\",\"service\":\"PricePulse Java API\"}"));
    server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool()); server.start(); System.out.println("PricePulse Java API running at http://localhost:"+port+" ("+products.size()+" products)");
  }
  static void reload() throws Exception {
    Map<String,List<String>> sales=new HashMap<>(); for(String[] r:csv(root.resolve("sample-data/price-pulse/sales_history.csv"))) sales.computeIfAbsent(r[0],k->new ArrayList<>()).add(r[1]+"|"+r[2]+"|"+r[3]);
    products.clear(); for(String[] r:csv(root.resolve("sample-data/price-pulse/catalogue.csv"))){if(r.length<8||r[0].equalsIgnoreCase("sku"))continue; List<String> hist=sales.getOrDefault(r[0],List.of()); List<Integer> units=new ArrayList<>();List<Double> prices=new ArrayList<>();List<String> months=new ArrayList<>();for(String h:hist){String[] x=h.split("\\|");months.add(x[0]);units.add(Integer.parseInt(x[1]));prices.add(Double.parseDouble(x[2]));}products.add(new Product(r[0],r[1],r[2],Integer.parseInt(r[3]),r[4],Double.parseDouble(r[5]),Double.parseDouble(r[6]),Integer.parseInt(r[7]),units,prices,months));}
    competitors.clear();for(String[] r:csv(root.resolve("sample-data/price-pulse/competitor_listings.csv"))){if(r.length<7||r[0].equalsIgnoreCase("competitor"))continue;competitors.add(new Competitor(r[0],r[1],Integer.parseInt(r[2]),r[3],Double.parseDouble(r[4]),Boolean.parseBoolean(r[5]),r[6]));}
  }
  static List<String[]> csv(Path path)throws Exception{List<String[]> out=new ArrayList<>();try(BufferedReader br=Files.newBufferedReader(path,StandardCharsets.UTF_8)){String s;while((s=br.readLine())!=null){List<String> cells=new ArrayList<>();StringBuilder c=new StringBuilder();boolean quote=false;for(int i=0;i<s.length();i++){char ch=s.charAt(i);if(ch=='"')quote=!quote;else if(ch==','&&!quote){cells.add(c.toString());c.setLength(0);}else c.append(ch);}cells.add(c.toString());out.add(cells.toArray(String[]::new));}}return out;}
  static void search(HttpExchange e)throws IOException{cors(e);if(e.getRequestMethod().equalsIgnoreCase("OPTIONS")){e.getResponseHeaders().set("Access-Control-Allow-Methods","GET, OPTIONS");send(e,204,"");return;}if(!e.getRequestMethod().equalsIgnoreCase("GET")){send(e,405,"{\"error\":\"GET required\"}");return;}String q="";String raw=e.getRequestURI().getRawQuery();if(raw!=null)for(String part:raw.split("&")){String[] kv=part.split("=",2);if(kv[0].equals("q")&&kv.length>1)q=URLDecoder.decode(kv[1],StandardCharsets.UTF_8).toLowerCase(Locale.ROOT).trim();}
    final String query=q; List<Product> found=products.stream().filter(p->(p.name()+" "+p.sku()+" "+p.category()).toLowerCase(Locale.ROOT).contains(query)).toList();StringBuilder b=new StringBuilder("{\"owner\":\"Alex Rivera\",\"source\":\"HackNova 2026 fictional starter dataset\",\"products\":[");for(int i=0;i<found.size();i++){if(i>0)b.append(',');b.append(json(found.get(i)));}b.append("]}");send(e,200,b.toString());}
  static String json(Product p){String key=groups.getOrDefault(p.sku(),"");List<Competitor> matches=competitors.stream().filter(c->!key.isEmpty()&&(c.title().toLowerCase(Locale.ROOT).contains(key)||key.equals("groundnut")&&c.title().toLowerCase(Locale.ROOT).contains("peanut"))).toList();List<Double> normalized=matches.stream().filter(Competitor::stock).map(c->c.price()*p.pack()/c.pack()).sorted().toList();double median=normalized.isEmpty()?p.price():normalized.size()%2==1?normalized.get(normalized.size()/2):(normalized.get(normalized.size()/2-1)+normalized.get(normalized.size()/2))/2;double margin=(p.price()-p.cost())/p.price()*100;double change=p.sales().size()>1?(p.sales().get(p.sales().size()-1)-p.sales().get(0))*100.0/p.sales().get(0):0;
    StringBuilder s=new StringBuilder("{\"sku\":").append(str(p.sku())).append(",\"name\":").append(str(p.name())).append(",\"category\":").append(str(p.category())).append(",\"packSize\":").append(p.pack()).append(",\"unit\":").append(str(p.unit())).append(",\"cost\":").append(p.cost()).append(",\"price\":").append(p.price()).append(",\"stock\":").append(p.stock()).append(",\"marketMedian\":").append(Math.round(median*100.0)/100.0).append(",\"marginPercent\":").append(Math.round(margin*10.0)/10.0).append(",\"salesChangePercent\":").append(Math.round(change*10.0)/10.0).append(",\"salesHistory\":[");for(int i=0;i<p.sales().size();i++){if(i>0)s.append(',');s.append("{\"month\":").append(str(p.months().get(i))).append(",\"units\":").append(p.sales().get(i)).append(",\"price\":").append(p.history().get(i)).append('}');}s.append("],\"competitors\":[");for(int i=0;i<matches.size();i++){Competitor c=matches.get(i);if(i>0)s.append(',');s.append("{\"name\":").append(str(c.name())).append(",\"title\":").append(str(c.title())).append(",\"price\":").append(c.price()).append(",\"normalizedPrice\":").append(Math.round(c.price()*p.pack()/c.pack()*100.0)/100.0).append(",\"inStock\":").append(c.stock()).append(",\"date\":").append(str(c.date())).append('}');}return s.append("]}").toString();}
  static String str(String s){return "\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","")+"\"";}
  static void cors(HttpExchange e){e.getResponseHeaders().set("Access-Control-Allow-Origin",System.getenv().getOrDefault("PRICEPULSE_FRONTEND_ORIGIN","http://localhost:3000"));e.getResponseHeaders().set("Vary","Origin");e.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");}
  static void send(HttpExchange e,int status,String body)throws IOException{byte[] bytes=body.getBytes(StandardCharsets.UTF_8);if(status==204){e.sendResponseHeaders(status,-1);return;}e.sendResponseHeaders(status,bytes.length);try(OutputStream o=e.getResponseBody()){o.write(bytes);}}
}
