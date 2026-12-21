package hollow;

import java.util.*;

/** Saved module graph. Coordinates are cell-local. Socket bits point S,W,N,E. */
final class Layout {
    static final int STEP=26;
    static final int[] DX={0,-1,0,1}, DZ={1,0,-1,0};
    enum Role { ENTRY, FIGHT, JUNCTION, ELITE, CACHE, BOSS }
    enum Style { LODGE, PIT, WAR_CAMP, GREAT_HALL, VESTIBULE, NAVE, OSSUARY, MAUSOLEUM }
    static final Style[] TRIBE={Style.LODGE,Style.PIT,Style.LODGE,Style.WAR_CAMP,Style.LODGE,Style.GREAT_HALL};
    static final Style[] LEGION={Style.VESTIBULE,Style.NAVE,Style.VESTIBULE,Style.OSSUARY,Style.OSSUARY,Style.MAUSOLEUM};
    long seed;
    int end;
    List<Node> nodes=new ArrayList<>();
    static final class Node {
        int x,z,y,rotation,w,h,parent,sockets;
        Role role;
        Style style;
        boolean cleared,rewarded;
        List<String> stones=new ArrayList<>();
        transient long soundAt;
        List<String> enemies=new ArrayList<>();
        int u(int a,int b){return (b-z)*DX[rotation]-(a-x)*DZ[rotation];}
        int v(int a,int b){return (a-x)*DX[rotation]+(b-z)*DZ[rotation];}
        boolean contains(int a,int b){
            int i=Math.abs(u(a,b)),j=Math.abs(v(a,b));
            if(i>w||j>h)return false;
            switch(style){
                case PIT:case GREAT_HALL:return i*i*h*h+j*j*w*w<=w*w*h*h;
                case WAR_CAMP:return i+j<=w+h-3;
                case NAVE:case MAUSOLEUM:return i<=w-3||j<=h-4;
                case OSSUARY:return i<=w-2||j<=2;
                default:return i+j<=w+h-2;
            }
        }
        int span(int dir){return (rotation&1)==(dir&1)?h:w;}
    }
    // Descend toward a child only when the destination belongs to that subtree.
    int nextRoom(int from,int to){
        if(from==to)return to;
        int child=to;
        while(nodes.get(child).parent>=0&&nodes.get(child).parent!=from)child=nodes.get(child).parent;
        return nodes.get(child).parent==from?child:nodes.get(from).parent;
    }
    boolean vacant(int x,int z){
        if(Math.abs(x)>208||Math.abs(z)>208)return false;
        for(Node n:nodes)if(n.x==x&&n.z==z)return false;
        return true;
    }
    void attach(int parent,int dir,Role role,boolean tribe,Random rng){
        Node n=new Node();n.role=role;n.rotation=dir;n.parent=parent;
        n.style=(tribe?TRIBE:LEGION)[role.ordinal()];
        int size=role==Role.BOSS?10:role==Role.ELITE||role==Role.FIGHT?7:5;
        n.w=size+rng.nextInt(2);n.h=size+rng.nextInt(2);
        if(parent>=0){
            Node p=nodes.get(parent);
            n.x=p.x+DX[dir]*STEP;n.z=p.z+DZ[dir]*STEP;
            n.y=p.y+(rng.nextInt(3)-1);
            n.sockets=1<<((dir+2)%4);p.sockets|=1<<dir;
        }
        nodes.add(n);
    }
    static Layout generate(long seed,int rank,boolean tribe){
        Layout l=new Layout();l.seed=seed;
        Random rng=new Random(seed);
        l.attach(-1,0,Role.ENTRY,tribe,rng);
        l.end=3+rank;
        // Monotone south or lateral steps leave an escape direction on every row.
        for(int i=1;i<=l.end;i++){
            Node p=l.nodes.get(i-1);
            int d=i==1?0:new int[]{0,1,3}[rng.nextInt(3)];
            if(!l.vacant(p.x+DX[d]*STEP,p.z+DZ[d]*STEP))d=0;
            l.attach(i-1,d,i==l.end?Role.BOSS:i%2==1?Role.FIGHT:Role.JUNCTION,tribe,rng);
        }
        List<Integer> candidates=new ArrayList<>();
        for(int i=1;i<l.end;i++)for(int d=0;d<4;d++)candidates.add(i*4+d);
        Collections.shuffle(candidates,rng);
        int count=1+rank/2+(rng.nextBoolean()?1:0);
        boolean treasure=rng.nextBoolean();
        for(int code:candidates){
            int d=code%4;Node p=l.nodes.get(code/4);
            if(!l.vacant(p.x+DX[d]*STEP,p.z+DZ[d]*STEP))continue;
            l.attach(code/4,d,treasure&&count==1?Role.CACHE:Role.ELITE,tribe,rng);
            if(--count==0)break;
        }
        return l;
    }
    static int key(int x,int z){return (x+256)*512+z+256;}
    static final class Tile {
        int x,z,y,room;
        boolean slab,wall;
        Tile(int x,int z,int y,int room){this.x=x;this.z=z;this.y=y;this.room=room;}
    }
    List<Tile> tiles(){
        Map<Integer,Tile> floor=new LinkedHashMap<>();
        for(int i=0;i<nodes.size();i++){
            Node n=nodes.get(i);
            for(int x=n.x-11;x<=n.x+11;x++)for(int z=n.z-11;z<=n.z+11;z++)
                if(n.contains(x,z))floor.put(key(x,z),new Tile(x,z,n.y,i));
            if(i==0)continue;
            Node p=nodes.get(n.parent);
            int d=n.rotation;
            for(int s=1;s<STEP;s++)for(int across=-2;across<=2;across++){
                int x=p.x+DX[d]*s+DZ[d]*across,z=p.z+DZ[d]*s-DX[d]*across;
                Tile t=new Tile(x,z,s<13?p.y:s>13?n.y:Math.min(p.y,n.y),-1);
                t.slab=s==13&&p.y!=n.y;
                floor.putIfAbsent(key(x,z),t);
            }
        }
        List<Tile> out=new ArrayList<>(floor.values());
        for(Tile t:out)for(int d=0;d<4;d++){
            int x=t.x+DX[d],z=t.z+DZ[d];
            Tile wall=new Tile(x,z,t.y,-1);wall.wall=true;
            floor.putIfAbsent(key(x,z),wall);
        }
        out=new ArrayList<>(floor.values());
        out.sort(Comparator.comparingInt(t->key(t.x>>4,t.z>>4)));
        return out;
    }
}
