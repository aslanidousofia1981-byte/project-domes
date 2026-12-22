
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Main {

  static final boolean DEBUG_PRINTS_ENABLED =
      System.getProperty("DEBUG_PRINTS_ENABLED") != null;

  static void DebugPrint(String format, Object... args) {
    if (DEBUG_PRINTS_ENABLED) {
      System.err.printf(format, args);
    }
  }

  static final int GALAXIES_CAP_N = 1024;
  static final int OCLUSTERS_CAP_M = 256;

  static class Ocluster {
    int cid;
    Planet orphans;
  }

  static class Galaxy {
    int gid;
    Solar solars;
    Solar ssentinel;
    Ocluster[] oclusters = new Ocluster[OCLUSTERS_CAP_M];
  }

  static class Solar {
    int sid;
    Planet planets;
    Solar next;
  }

  static class Planet {
    int pid;
    int distance;
    Planet previous;
    Planet next;
  }

  static Galaxy[] Galaxies = new Galaxy[GALAXIES_CAP_N];

  //Helper functions

  static int currentGalaxy;

  static void EventBigBang() {
    DebugPrint("B\n");

    for(int i=0;i<GALAXIES_CAP_N;i++){ //arxikopoihsh twn 1024 galaxiwn
      Galaxies[i] = new Galaxy();
      Galaxies[i].gid = Integer.MAX_VALUE;
      Galaxies[i].solars = null;
      Galaxies[i].ssentinel = null;
      for(int j=0;j<OCLUSTERS_CAP_M;j++){
        Galaxies[i].oclusters[j] = new Ocluster(); //arxikopoihsh twn 256 orfanwn planhtwn gia kathe enan apo toys 1024 galaxies
        Galaxies[i].oclusters[j].cid = Integer.MAX_VALUE;
        Galaxies[i].oclusters[j].orphans = null;
      }
    }

    currentGalaxy = 0;

    System.out.println("B DONE");
  }

  static void EventGalaxyCreation(int gid) {
    DebugPrint("G %d\n", gid);

    if(currentGalaxy<GALAXIES_CAP_N){
      Galaxy newGalaxy = Galaxies[currentGalaxy]; //add neoy galaxia ston pinaka twn galaxiwn an yparxei xwros
      newGalaxy.gid = gid;

      Solar newGalaxySolarsSsentinel = new Solar(); //adeia lista twn solar systems toy sygkekrimenou galaxia
      newGalaxySolarsSsentinel.sid = Integer.MAX_VALUE; 
      newGalaxySolarsSsentinel.planets = null;
      newGalaxySolarsSsentinel.next = null;

      newGalaxy.solars = newGalaxySolarsSsentinel; 
      newGalaxy.ssentinel = newGalaxySolarsSsentinel;

      for(int j=0;j<OCLUSTERS_CAP_M;j++){ ////adeios pinakas twn 256 orfanwn planhtwn toy sygkekrimenou galaxia
        newGalaxy.oclusters[j].cid = Integer.MAX_VALUE;
        newGalaxy.oclusters[j].orphans = null;
      }

      currentGalaxy++;

      System.out.println("G " + gid);
      System.out.print("  Galaxies = ");
      for(int i=0;i<currentGalaxy;i++){
        System.out.print(Galaxies[i].gid);
        if(i<currentGalaxy-1){
          System.out.print(", ");
        }
      }
      System.out.println();
      System.out.println("DONE");
    }
  }

  static void EventStarBirth(int sid, int gid) {
    DebugPrint("S %d %d\n", sid, gid);

    Galaxy thisGalaxy = null;
    for(int i=0;i<currentGalaxy;i++){
      if(Galaxies[i].gid == gid){
        thisGalaxy = Galaxies[i];
        break;
      }
    }

    if(thisGalaxy != null){
      Solar thisSolar = new Solar(); //neo solar system toy galaxia gid
      thisSolar.sid = sid; //neos hlios sid toy neoy solar system 
      thisSolar.planets = null;
      thisSolar.next = thisGalaxy.solars; //add toy neoy solar system sthn lista twn solars systems toy sygkekrimenou galaxia
      
      if(thisGalaxy.solars == thisGalaxy.ssentinel){ //an h lista einai adeia to neo solar system ginetai kai arxh kai telos ths listas twn solar systems
        thisGalaxy.ssentinel.next = thisSolar; 
        thisGalaxy.solars = thisSolar;
      }else{ //an h lista den einai adeia to neo solar system ginetai mono h arxh ths listas twn solar systems
        thisGalaxy.solars = thisSolar; 
      }
    }

    System.out.println("S " + sid + " " + gid);
    System.out.print("  Solars = ");
    if(thisGalaxy != null){
      Solar currentSolar = thisGalaxy.solars;
      boolean isFirst = true;
      while(currentSolar != null && currentSolar != thisGalaxy.ssentinel){
        if(!isFirst){
          System.out.print(", ");
        }
        System.out.print(currentSolar.sid);
        isFirst = false; 
        currentSolar = currentSolar.next;
      }
    }
    System.out.println();
    System.out.println("DONE"); 
  }

  static void EventPlanetCreation(int pid, int distance, int sid) {
    DebugPrint("P %d %d %d\n", pid, distance, sid);

    Solar thisSolar = null;
    for(int i=0;i<currentGalaxy;i++){
      Solar currentSolar = Galaxies[i].solars;
      while(currentSolar != null && currentSolar != Galaxies[i].ssentinel){
        if(currentSolar.sid == sid){
          thisSolar = currentSolar;
          break;
        }
        currentSolar = currentSolar.next;
      }
      if(thisSolar != null)break;
    }

    if(thisSolar != null){
      Planet newPlanet = new Planet();
      newPlanet.pid = pid; //neos planhths pid toy solar system sid
      newPlanet.previous = null;
      newPlanet.next = null;

      //lista planhtwn
      Planet firstPlanet = thisSolar.planets;
      Planet currentPlanet = firstPlanet;
      Planet previousPlanet = null;

      int distanceFromPreviousPlanets = 0;

      while(currentPlanet != null && (currentPlanet.distance + distanceFromPreviousPlanets)<=distance){ //poy prepei na mpei o neos planhths sthn lista planhtwn toy sygkekrimenou solar system
        distanceFromPreviousPlanets += currentPlanet.distance;
        previousPlanet = currentPlanet;
        currentPlanet = currentPlanet.next;         
      }

      if(previousPlanet == null){ //an prepei na mpei sthn arxh ths listas planhtwn

        newPlanet.distance = distance; //apostash apo ton prohgoymeno planhth = apostash apo ton hlio
        newPlanet.next = firstPlanet;

        if(firstPlanet != null){ //an h lista planhtwn den htan adeia prin apo ton neo planhth
          firstPlanet.previous = newPlanet;
          firstPlanet.distance = (firstPlanet.distance - newPlanet.distance);
        }

        thisSolar.planets = newPlanet; //nea arxh ths listas planhtwn 

      }else{ //an prepei na mpei opoudhpote allou apo ths arxh ths listas planhtwn

        newPlanet.distance = (distance - distanceFromPreviousPlanets); //apostash apo ton prohgoymeno planhth = apostash apo ton hlio - apostash prohgoymenwn planhtwn
        newPlanet.previous = previousPlanet;
        newPlanet.next = currentPlanet;

        previousPlanet.next = newPlanet; //o epomenos toy prohgoymenoy einai o neos

        if(currentPlanet != null){ //an yparxei epomenos:
          currentPlanet.previous = newPlanet; //o prohgoymenos toy epomenoy einai o neos
          currentPlanet.distance = (currentPlanet.distance - newPlanet.distance);
        }
      }
    }

    System.out.println("P " + pid + " " + distance + " " + sid);
    if(thisSolar != null){
      Planet PlanetforPrint = thisSolar.planets;
      while(PlanetforPrint != null){
        int ppid = 0; //previous pid
        if(PlanetforPrint.previous != null){
          ppid = PlanetforPrint.previous.pid;
        }
        int npid = 0; //next pid
        if(PlanetforPrint.next != null){
          npid = PlanetforPrint.next.pid;
        }
        System.out.println("  " + PlanetforPrint.pid + " : " + PlanetforPrint.distance + " : " + ppid + " : " + npid);
        PlanetforPrint = PlanetforPrint.next;
      }
    }
    System.out.println("DONE");
  }

  static void EventStarDeath(int sid, int distance) {
    DebugPrint("D %d %d\n", sid, distance);

    Galaxy thisGalaxy = null;
    Solar thisSolar = null;
    for(int i=0;i<currentGalaxy;i++){
      Solar currentSolar = Galaxies[i].solars;
      while(currentSolar != null && currentSolar != Galaxies[i].ssentinel){
        if(currentSolar.sid == sid){
          thisGalaxy = Galaxies[i];
          thisSolar = currentSolar;
          break;
        }
        currentSolar = currentSolar.next;
      }
      if(thisSolar != null)break;
    }

    Planet savedPlanets = null;
    if(thisSolar != null){
      Planet currentPlanet = thisSolar.planets;
      int distanceFromPreviousPlanets = 0;

      while(currentPlanet != null){ //pername apo olh thn lista twn planhtwn toy solar system sid toy galaxia gid
        distanceFromPreviousPlanets += currentPlanet.distance;
        if(distanceFromPreviousPlanets >= distance){ //planhtes me distance apo ton hlio < distance ,diagrafontai, planhtes me distance apo ton hlio >= distance ,swzwntai.
          savedPlanets = currentPlanet;
          if(savedPlanets.previous != null){ 
            savedPlanets.previous.next = null;
            savedPlanets.previous = null;
          }
          break;
        }
        currentPlanet = currentPlanet.next;
      }
      if(savedPlanets != null){

        Planet saved = savedPlanets;
        while(saved != null){
          saved.distance = 0; //distance=0 gia olous toys planhtes poy swzwntai
          saved = saved.next;
        }
        int s = 0;
        Planet S = savedPlanets;
        while(S != null){
          s++;
          S = S.next;
        }

        //Taksinomhsh:Ask 1 Seira Ask 2
        Planet Sorted = null;
        Planet notSorted = null;
        for(int i=0;i<s-1;i++){
          if(Sorted == null){
            notSorted = savedPlanets;
          }else{
            notSorted = Sorted.next;
          }
          Planet min = notSorted;
          Planet currentNode = notSorted.next;
          while(currentNode != null){
            if(currentNode.pid < min.pid){
              min = currentNode;
            }
            currentNode = currentNode.next;
          }
          if(min != notSorted){
            if(notSorted == savedPlanets){
              savedPlanets = min;
            }
            if(min.previous != null){
              min.previous.next = min.next;
            }
            if(min.next != null){
              min.next.previous = min.previous;
            }
            if(Sorted != null){
              min.next = Sorted.next;
              if(Sorted.next != null){
                Sorted.next.previous = min;
              }
              Sorted.next = min;
              min.previous = Sorted;
            }else{
              min.next = notSorted;
              notSorted.previous = min;
              min.previous = null;
            }
          }
          Sorted = min;
        }
      
        //Anazhthsh:Ask 2 Seira Ask 2
        int empty = Integer.MIN_VALUE;
        if(thisGalaxy.oclusters[0].cid == Integer.MAX_VALUE){
          empty = 0;
        }else{
          int i = 1;
          while(i<OCLUSTERS_CAP_M && thisGalaxy.oclusters[i].cid != Integer.MAX_VALUE){
            i = i * 2;
          }
          int floor = i / 2;
          int ceiling;
          if(i<OCLUSTERS_CAP_M){
            ceiling = i;
          }else{
            ceiling = OCLUSTERS_CAP_M - 1;
          }
          while(floor <= ceiling){
            int between = (floor + ceiling) / 2;
            if(thisGalaxy.oclusters[between].cid == Integer.MAX_VALUE){
              empty = between;
              ceiling = between - 1;
            }else{
              floor = between + 1;
            }
          }
        }
        if(empty != Integer.MIN_VALUE){

          thisGalaxy.oclusters[empty].cid = sid;
          thisGalaxy.oclusters[empty].orphans = savedPlanets;
        }
      }
    
      //Diagrafh
      Solar previousSolar = null;
      Solar SoonDeletedSolar = thisGalaxy.solars;

      while(SoonDeletedSolar != thisGalaxy.ssentinel && SoonDeletedSolar.sid != sid){
        previousSolar = SoonDeletedSolar;
        SoonDeletedSolar = SoonDeletedSolar.next;
      }
      if(SoonDeletedSolar != thisGalaxy.ssentinel){

        if(previousSolar == null){ //an to solar system sid htan sthn arxh ths listas twn solar systems
          thisGalaxy.solars = SoonDeletedSolar.next;
        }else{ //an to solar system sid htan opoudhpote allou apo ths arxh ths listas twn solar systems
          previousSolar.next = SoonDeletedSolar.next;
        }

        if(thisGalaxy.ssentinel.next == SoonDeletedSolar){ //an to solar system sid to opoio efage delete htan sto telos ths listas twn solar systems
          if(previousSolar != null){
            thisGalaxy.ssentinel.next = previousSolar; //to neo teleytaio solar system einai to prohgoymeno toy deleted
          }else{
            thisGalaxy.ssentinel.next = thisGalaxy.ssentinel; //no solars systems left
          }
        }
      }
    }

    System.out.println("D " + sid + " " + distance);
    if(thisGalaxy != null){
      System.out.print("  Solars = ");
      Solar SolarforPrint = thisGalaxy.solars;
      boolean isFirstS = true;
      while(SolarforPrint != thisGalaxy.ssentinel){
        if(!isFirstS){
          System.out.print(", ");
        }
        System.out.print(SolarforPrint.sid);
        isFirstS = false;
        SolarforPrint = SolarforPrint.next;
      }
      System.out.println();

      System.out.print("  OrphansC = ");
      boolean isFirstC = true;
      for(int i=0;i<OCLUSTERS_CAP_M;i++){
        if(thisGalaxy.oclusters[i].cid != Integer.MAX_VALUE){
          if(!isFirstC){
            System.out.print(", ");
          }
          System.out.print(thisGalaxy.oclusters[i].cid);
          isFirstC = false;
        }
      }
      System.out.println();

      System.out.print("  Orphans = ");
      if(savedPlanets != null){
        Planet OrphanforPrint = savedPlanets;
        boolean isFirstO = true;
        while(OrphanforPrint != null){
          if(!isFirstO){
            System.out.print(", ");
          }
          System.out.print(OrphanforPrint.pid);
          isFirstO = false;
          OrphanforPrint = OrphanforPrint.next;
        }
      }
      System.out.println();
    }
    System.out.println("DONE");
  }

  static void EventPlanetOrphanCrash(int oid, int pid) {
    DebugPrint("O %d %d\n", oid, pid);

    Solar thisSolar = null;
    Planet thisPlanet = null;
    Ocluster thisOcluster = null;
    Planet thisOrphanPlanet = null;

    for(int i=0;i<currentGalaxy;i++){ //psaxnoume ton planhth pid sta solar systems toy galaxia
      Solar currentSolar = Galaxies[i].solars;
      while(currentSolar != null && currentSolar != Galaxies[i].ssentinel){
        Planet planet = currentSolar.planets;
        while(planet != null){
          if(planet.pid == pid){
            thisSolar = currentSolar;
            thisPlanet = planet;
            break;
          }
          planet = planet.next;
        }
        if(thisPlanet != null)break;
        currentSolar = currentSolar.next;
      }
      if(thisPlanet != null)break;
    }
    
    for(int i=0;i<currentGalaxy;i++){ //psaxnoume ton orphan plnhth oid sta oclusters toy galaxia
      for(int j=0;j<OCLUSTERS_CAP_M;j++){
        if(Galaxies[i].oclusters[j].cid != Integer.MAX_VALUE){
          Planet orphan = Galaxies[i].oclusters[j].orphans;
          while(orphan != null){
            if(orphan.pid == oid){
              thisOcluster = Galaxies[i].oclusters[j];
              thisOrphanPlanet = orphan;
              break;
            }
            orphan = orphan.next;
          }
        }
        if(thisOrphanPlanet != null)break;      
      }
      if(thisOrphanPlanet != null)break;
    }

    if(thisSolar!=null && thisPlanet!=null &&  thisOcluster!=null && thisOrphanPlanet!=null){
      //diagrafh planhth pid apo thn lista planhtwn
      if(thisPlanet.next != null){
        thisPlanet.next.distance += thisPlanet.distance;
      }

      if(thisPlanet.previous == null){ //an einai sthn arxh ths listas
        thisSolar.planets = thisPlanet.next;
        if(thisPlanet.next != null){
          thisPlanet.next.previous = null;
        }
      }else{ //an einai opoudhpote allou apo thn arxh ths listas
        thisPlanet.previous.next = thisPlanet.next;
        if(thisPlanet.next != null){
          thisPlanet.next.previous = thisPlanet.previous;
        }
      }

      //diagrafh orphan planhth oid apo thn lista orphanwn planhtwn
      if(thisOrphanPlanet.previous == null){ //an einai sthn arxh ths listas
        thisOcluster.orphans = thisOrphanPlanet.next;
        if(thisOrphanPlanet.next != null){
          thisOrphanPlanet.next.previous = null;
        }
      }else{ //an einai opoudhpote allou apo thn arxh ths listas
        thisOrphanPlanet.previous.next = thisOrphanPlanet.next;
        if(thisOrphanPlanet.next != null){
          thisOrphanPlanet.next.previous = thisOrphanPlanet.previous;
        }
      }
    }

    System.out.println("O " + oid + " " + pid);
    System.out.println("  Planets = ");
    if(thisSolar != null){
      Planet currentPlanet = thisSolar.planets;
      while(currentPlanet != null){
        int ppid = 0;
        if(currentPlanet.previous != null){
          ppid = currentPlanet.previous.pid;
        }
        int npid = 0;
        if(currentPlanet.next != null){
          npid = currentPlanet.next.pid;
        }
        System.out.println("    " + currentPlanet.pid + " : " + currentPlanet.distance + " : " + ppid + " : " + npid);
        currentPlanet = currentPlanet.next;
      }
    }
    System.out.print("  Orphans = ");
    if(thisOcluster != null){
      Planet currentOrphanPlanet = thisOcluster.orphans;
      boolean isFirst = true;
      while(currentOrphanPlanet != null){
        if(!isFirst){
          System.out.print(", ");
        }
        System.out.print(currentOrphanPlanet.pid);
        isFirst = false;
        currentOrphanPlanet = currentOrphanPlanet.next;
      }
      System.out.println();
    }  
    System.out.println("DONE");
  }

  static void EventGalaxyMerge(int gid1, int gid2) {
    DebugPrint("M %d %d\n", gid1, gid2);

    Galaxy galaxy1 = null;
    Galaxy galaxy2 = null;
    int galaxy2pos = Integer.MIN_VALUE; //gia delete

    for(int i=0;i<currentGalaxy;i++){
      if(Galaxies[i].gid == gid1){
        galaxy1 = Galaxies[i];
      }
      if(Galaxies[i].gid == gid2){
        galaxy2 = Galaxies[i];
        galaxy2pos = i;
      }
      if(galaxy1!=null && galaxy2!=null){
        break;
      }
    }

    System.out.println("M " + gid1 + " " + gid2);
    if(galaxy1 != null && galaxy2 != null){
      System.out.print("  Solars1 = ");
      Solar currentSolarGalaxy1 = galaxy1.solars;
      boolean isFirstS1 = true;
      while(currentSolarGalaxy1 != null && currentSolarGalaxy1 != galaxy1.ssentinel){
        if(!isFirstS1){
          System.out.print(", ");
        }  
        System.out.print(currentSolarGalaxy1.sid);
        isFirstS1 = false;
        currentSolarGalaxy1 = currentSolarGalaxy1.next;
      }
      System.out.println();

      System.out.print("  OrphansC1 = ");
      boolean isFirstC1 = true;
      for(int i =0;i<OCLUSTERS_CAP_M;i++){
        if(galaxy1.oclusters[i].cid != Integer.MAX_VALUE){
          if(!isFirstC1){
            System.out.print(", ");
          }
          System.out.print(galaxy1.oclusters[i].cid);
          isFirstC1 = false;
        }
      }
      System.out.println();

      System.out.print("  Solars2 = ");
      Solar currentSolarGalaxy2 = galaxy2.solars;
      boolean isFirstS2 = true;
      while(currentSolarGalaxy2 != null && currentSolarGalaxy2 != galaxy2.ssentinel){
        if(!isFirstS2){
          System.out.print(", ");
        }
        System.out.print(currentSolarGalaxy2.sid);
        isFirstS2 = false;
        currentSolarGalaxy2 = currentSolarGalaxy2.next;
      }
      System.out.println();

      System.out.print("  OrphansC2 = ");
      boolean isFirstC2 = true;
      for(int i=0;i<OCLUSTERS_CAP_M;i++){
        if(galaxy2.oclusters[i].cid != Integer.MAX_VALUE){
          if(!isFirstC2){
            System.out.print(", ");
          }
          System.out.print(galaxy2.oclusters[i].cid);
          isFirstC2 = false;
        }
      }
      System.out.println();

      //sygxwneysh twn solar systems twn galaxiwn gid1 gid2 ston galaxia gid1
      boolean galaxy1HasSolarSystems = (galaxy1.solars != galaxy1.ssentinel);
      boolean galaxy2HasSolarSystems = (galaxy2.solars != galaxy2.ssentinel);

      if(galaxy1HasSolarSystems && galaxy2HasSolarSystems){
        Solar lastSolarGalaxy1 = galaxy1.ssentinel.next; 
        Solar firstSolarGalaxy2 = galaxy2.solars;
        Solar lastSolarGalaxy2 = galaxy2.ssentinel.next;

        lastSolarGalaxy1.next = firstSolarGalaxy2;         
        lastSolarGalaxy2.next = galaxy1.ssentinel;      
        galaxy1.ssentinel.next = lastSolarGalaxy2;
        //sygxwnemenh lista solar systems: galaxy1.solars (arxh) galaxy1.ssentinel.next=galaxy2.ssentinel.next (telos)
      }else if(!galaxy1HasSolarSystems && galaxy2HasSolarSystems){
        Solar firstSolarGalaxy2 = galaxy2.solars;        
        Solar lastSolarGalaxy2 = galaxy2.ssentinel.next;

        galaxy1.solars = firstSolarGalaxy2;             
        lastSolarGalaxy2.next = galaxy1.ssentinel;
        galaxy1.ssentinel.next = lastSolarGalaxy2;
        //sygxwnemenh lista solar systems: galaxy1.solars=galaxy2solars (arxh) galaxy1.ssentinel.next=galaxy2.ssentinel.next (telos)
      }else if(galaxy1HasSolarSystems && !galaxy2HasSolarSystems){
        //sygxwnemenh lista solar systems: galaxy1.solars (arxh) galaxy1.ssentinel.next (telos)
      }else{ //!galaxy1HasSolarSystems && !galaxy2HasSolarSystems
        //sygxwnemenh lista solar systems: null
      }

      //sygxwneysh twn oclusters twn galaxiwn gid1 gid2
      int m1 = 0;
      while(m1<OCLUSTERS_CAP_M && galaxy1.oclusters[m1].cid != Integer.MAX_VALUE){
        m1++;
      }
      int m2 = 0;
      while(m2<OCLUSTERS_CAP_M && galaxy2.oclusters[m2].cid != Integer.MAX_VALUE){
        m2++;
      }
      int min;
      if(m1<m2){
        min = m1;
      }else{
        min = m2;
      }

      for(int i=0;i<min;i++){
        Planet OphOc1 = galaxy1.oclusters[i].orphans; //OphOc1:arxh twn orphan planets toy ocluster i toy galaxia 1
        Planet OphOc2 = galaxy2.oclusters[i].orphans; //OphOc2:arxh twn orphan planets toy ocluster i toy galaxia 2

        if(OphOc1 != null && OphOc2 != null){
          Planet firstOphOc = null; //firstOphOc:arxh ths sygxwnemenhs listas twn orphan planets toy ocluster i
          Planet lastOphOc = null; //lastOphOc:telos ths sygxwnemenhs listas twn orphan planets toy ocluster i 

          if(OphOc1.pid<OphOc2.pid){
            firstOphOc = OphOc1;
            OphOc1 = OphOc1.next;
          }else{
            firstOphOc = OphOc2;
            OphOc2 = OphOc2.next;
          }
          lastOphOc = firstOphOc;

          while(OphOc1 != null && OphOc2 != null){
            if(OphOc1.pid<OphOc2.pid){
              lastOphOc.next = OphOc1;
              OphOc1.previous = lastOphOc;
              OphOc1 = OphOc1.next;
            }else{
              lastOphOc.next = OphOc2;
              OphOc2.previous = lastOphOc;
              OphOc2 = OphOc2.next;
            }
            lastOphOc = lastOphOc.next;
          }

          if(OphOc1 != null){
            lastOphOc.next = OphOc1;
            OphOc1.previous = lastOphOc;
          }else if(OphOc2 != null){
            lastOphOc.next = OphOc2;
            OphOc2.previous = lastOphOc;
          }
          galaxy1.oclusters[i].orphans = firstOphOc;
          //sygxwnemenh lista orphan planets: galaxy1.oclusters[i].orphans=firstOphOc (arxh)
        }else if(OphOc1 == null && OphOc2 !=null){
          galaxy1.oclusters[i].orphans = OphOc2;
          //sygxwnemenh lista orphan planets: galaxy1.oclusters[i].orphans=OphOc2 (arxh)
        }else if(OphOc1 != null && OphOc2 == null){
          //sygxwnemenh lista orphan planets: galaxy1.oclusters[i].orphans=OphOc1 (arxh)
        }else{ //OphOc1 == null && OphOc2 == null
          //sygxwnemenh lista orphan planets: null
        }
      }

      if(m2>min){
        for(int j=min;j<m2;j++){ 
          galaxy1.oclusters[j].cid = galaxy2.oclusters[j].cid;
          galaxy1.oclusters[j].orphans = galaxy2.oclusters[j].orphans;
        }
      }else if(m1>min){}

      //diagrafh galaxia gid2 apo pinaka galaxiwn
      Galaxies[galaxy2pos] = Galaxies[currentGalaxy-1];

      Galaxies[currentGalaxy-1] = new Galaxy();
      Galaxies[currentGalaxy-1].gid = Integer.MAX_VALUE;
      Galaxies[currentGalaxy-1].solars = null;
      Galaxies[currentGalaxy-1].ssentinel = null;
      for(int i=0;i<OCLUSTERS_CAP_M;i++){
        Galaxies[currentGalaxy-1].oclusters[i] = new Ocluster();
        Galaxies[currentGalaxy-1].oclusters[i].cid = Integer.MAX_VALUE;
        Galaxies[currentGalaxy-1].oclusters[i].orphans = null;
      }
      currentGalaxy--;

      System.out.print("  Solars3 = ");
      currentSolarGalaxy1 = galaxy1.solars;
      boolean isFirstS3 = true;
      while(currentSolarGalaxy1 != null && currentSolarGalaxy1 != galaxy1.ssentinel){
        if(!isFirstS3){
          System.out.print(", ");
        }
        System.out.print(currentSolarGalaxy1.sid);
        isFirstS3 = false;
        currentSolarGalaxy1 = currentSolarGalaxy1.next;
      }
      System.out.println();

      System.out.print("  OrphansC3 = ");
      boolean isFirstC3 = true;
      for(int i=0;i<OCLUSTERS_CAP_M;i++){
        if(galaxy1.oclusters[i].cid != Integer.MAX_VALUE){
          if(!isFirstC3){
            System.out.print(", ");
          }
          System.out.print(galaxy1.oclusters[i].cid);
          isFirstC3 = false;
        }
      }
      System.out.println();
    }
    System.out.println("DONE");
  }

  static void EventOrphansClusterCrash(int cid1, int cid2, int cid3) {
    DebugPrint("C %d %d %d\n", cid1, cid2, cid3);
    // TODO: Student Implementation (Bonus)
  }
  static void EventEndOfWorld() {
    DebugPrint("E\n");
    // TODO: Student Implementation (Bonus)
  }

  static void EventFindInRange(int pid, int distance) {
    DebugPrint("F %d %d\n", pid, distance);
    
    Planet thisPLanet = null;
    for(int i=0;i<currentGalaxy;i++){
      Solar currentSolar = Galaxies[i].solars;
      while(currentSolar != null && currentSolar!= Galaxies[i].ssentinel){
        Planet currentPlanet = currentSolar.planets;
        while(currentPlanet != null){
          if(currentPlanet.pid == pid){
            thisPLanet = currentPlanet;
            break;
          }
          currentPlanet = currentPlanet.next;
        }
        if(thisPLanet != null)break;
        currentSolar = currentSolar.next;
      }
      if(thisPLanet != null)break; 
    }

    System.out.println("F " + pid + " " + distance);

    if(thisPLanet != null){
      Planet planetOnTheLeft = thisPLanet;
      int sumOnTheLeft = 0;
      while(planetOnTheLeft.previous!=null && (planetOnTheLeft.distance+sumOnTheLeft)<=distance){
        sumOnTheLeft += planetOnTheLeft.distance;
        planetOnTheLeft = planetOnTheLeft.previous;
      }

      Planet planetOnTheRight = thisPLanet;
      int sumOnTheRight = 0;
      while(planetOnTheRight.next!=null && (planetOnTheRight.next.distance+sumOnTheRight)<=distance){
        sumOnTheRight += planetOnTheRight.next.distance;
        planetOnTheRight = planetOnTheRight.next;
      }

      Planet currentPlanet = planetOnTheLeft;
      while(currentPlanet != null){ //apo ton planhth sta pio aristera
        int ppid; //previous pid
        if(currentPlanet.previous != null){
          ppid = currentPlanet.previous.pid;
        }else{
          ppid = 0;
        }
        int npid; //next pid
        if(currentPlanet.next != null){
          npid = currentPlanet.next.pid;
        }else{
          npid = 0;
        }
        System.out.println("  " + currentPlanet.pid + " : " + currentPlanet.distance + " : " + ppid + " : " + npid);
        if(currentPlanet == planetOnTheRight)break; //mexri ton planhth sta pio deksia
        currentPlanet = currentPlanet.next;
      }
    }
    System.out.println("DONE");
  }

  static void EventPrintSolar(int sid) {
    DebugPrint("H %d\n", sid);

    Solar thisSolar = null;
    for(int i=0;i<currentGalaxy;i++){
      Solar currentSolar = Galaxies[i].solars;
      while(currentSolar != null && currentSolar != Galaxies[i].ssentinel){
        if(currentSolar.sid == sid){
          thisSolar = currentSolar;
          break;
        }
        currentSolar = currentSolar.next;
      }
      if(thisSolar != null)break;
    }

    System.out.println("H " + sid);
    System.out.println("  Planets = ");

    if(thisSolar != null){
      Planet currentPlanet = thisSolar.planets;
      while(currentPlanet != null){
        int ppid;
        if(currentPlanet.previous != null){
          ppid = currentPlanet.previous.pid;
        }else{
          ppid = 0;
        }
        int npid;
        if(currentPlanet.next != null){
          npid = currentPlanet.next.pid;
        }else{
          npid = 0;
        }
        System.out.println("    " + currentPlanet.pid + " : " + currentPlanet.distance + " : " + ppid + " : " + npid);
        currentPlanet = currentPlanet.next;
      }
    } 
    System.out.println("DONE");
  }

  static void EventPrintOrphanCluster(int cid) {
    DebugPrint("I %d\n", cid);

    Ocluster thisOcluster = null;
    for(int i=0;i<currentGalaxy;i++){
      for(int j=0;j<OCLUSTERS_CAP_M;j++){
        if(Galaxies[i].oclusters[j].cid == cid){
          thisOcluster = Galaxies[i].oclusters[j];
          break;
        }
        if(Galaxies[i].oclusters[j].cid == Integer.MAX_VALUE){
          break;
        }
      }
      if(thisOcluster != null)break; 
    }

    System.out.println("I " + cid);
    System.out.println("  Orphans = ");

    if(thisOcluster != null){
      Planet currentOrphanPlanet = thisOcluster.orphans;
      while(currentOrphanPlanet != null){
        int ppid;
        if(currentOrphanPlanet.previous != null){
          ppid = currentOrphanPlanet.previous.pid;
        }else{
          ppid = 0;
        }
        int npid;
        if(currentOrphanPlanet.next != null){
          npid = currentOrphanPlanet.next.pid;
        }else{
          npid = 0;
        }
        System.out.println("    " + currentOrphanPlanet.pid + " : " + ppid + " : " + npid);
        currentOrphanPlanet = currentOrphanPlanet.next;
      }
    }
    System.out.println("DONE");
  }

  static void EventPrintGalaxy(int gid) {
    DebugPrint("J %d\n", gid);
   
    Galaxy thisGalaxy = null;
    for(int i=0;i<currentGalaxy;i++){
      if(Galaxies[i].gid == gid){
        thisGalaxy = Galaxies[i];
        break;
      }
    }

    System.out.println("J " + gid);
    System.out.println("  Solars = ");
    if(thisGalaxy != null){
      Solar currentSolar = thisGalaxy.solars;
      while(currentSolar != null && currentSolar != thisGalaxy.ssentinel){
        EventPrintSolar(currentSolar.sid);
        currentSolar = currentSolar.next;
      }
    }
    System.out.println("  Orphan planets clusters = ");
    if(thisGalaxy != null){
      for(int i=0;i<OCLUSTERS_CAP_M;i++){
        if(thisGalaxy.oclusters[i].cid != Integer.MAX_VALUE){
          EventPrintOrphanCluster(thisGalaxy.oclusters[i].cid);
        }
      }
    }
    System.out.println("DONE");
  }

  static void EventPrintUniverse() {
    DebugPrint("U\n");

    System.out.println("U");
    for(int i=0;i<currentGalaxy;i++){
      EventPrintGalaxy(Galaxies[i].gid);
    }
    System.out.println("DONE");
  }

  /*** Parsing Utilities ***/

  static boolean IsSpace(char c) {
    return c == ' ' || c == '\t' || c == '\n' || c == 0x0B || c == '\f'
        || c == '\r';
  }

  static String TrimLine(String line) {
    int start = 0;
    int end = line.length();
    while (start < end && IsSpace(line.charAt(start)))
      start += 1;
    while (end > start && IsSpace(line.charAt(end - 1)))
      end -= 1;
    return line.substring(start, end);
  }

  static boolean IsEmptyLine(String line) {
    if (line == null || line.isEmpty())
      return true;
    for (int i = 0; i < line.length(); ++i)
      if (!IsSpace(line.charAt(i)))
        return false;
    return true;
  }

  static int ScanInts(String args, int expected, int[] out) {
    int pos = 0;
    int n = args.length();
    int count = 0;
    while (count < expected) {
      while (pos < n && IsSpace(args.charAt(pos)))
        pos += 1;
      if (pos >= n)
        return (count == 0) ? -1 : count;
      boolean negative = false;
      if (args.charAt(pos) == '+' || args.charAt(pos) == '-') {
        negative = (args.charAt(pos) == '-');
        pos += 1;
      }
      int digitsStart = pos;
      long value = 0;
      while (pos < n && args.charAt(pos) >= '0' && args.charAt(pos) <= '9') {
        if (value <= Integer.MAX_VALUE) 
          value = value * 10 + (args.charAt(pos) - '0');
        pos += 1;
      }
      if (pos == digitsStart) 
        return count;
      if (negative)
        value = -value;
      if (value > Integer.MAX_VALUE)
        value = Integer.MAX_VALUE;
      if (value < Integer.MIN_VALUE)
        value = Integer.MIN_VALUE;
      out[count] = (int) value;
      count += 1;
    }
    return count;
  }

  static void ReportOutOfBounds(String line, int lineIdx, int arg,
                                int minLimit, int maxLimit) {
    if ((minLimit <= arg) && (arg < maxLimit))
      return;
    System.err.printf("On line %d: %s\n", lineIdx, line);
    System.err.printf("argument %d out of bounds [%d, %d)\n", arg, minLimit,
                      maxLimit);
    System.exit(1);
  }

  static void ReportInvalidParse(String line, int lineIdx, int actual,
                                 int expected) {
    if (actual == expected)
      return;
    System.err.printf("On line %d: %s\n", lineIdx, line);
    System.err.printf(
        "sscanf argument assignment error: expected %d, assigned %d\n",
        expected, actual);
    System.exit(1);
  }

  public static void main(String[] argv) {
    if (argv.length != 1) {
      System.err.printf("Invalid number of arguments\n");
      System.exit(1);
    }
    BufferedReader inputFile = null;
    try {
      inputFile = new BufferedReader(new FileReader(argv[0]));
    } catch (IOException e) {
      System.err.printf("fopen error (Invalid path ?)\n");
      System.exit(1);
    }
    final int INT_MAX = Integer.MAX_VALUE;
    int[] a = new int[3]; 
    try {
      String line;
      for (int lineIdx = 1; (line = inputFile.readLine()) != null;
           ++lineIdx) { 
        line = TrimLine(line);
        if (IsEmptyLine(line)) {
          continue; 
        }
        char cmd = line.charAt(0);
        String args = line.substring(1);
        if (cmd == '#') {
          continue; 
        }
        if (cmd == 'B') {
          EventBigBang();
          continue;
        }
        if (cmd == 'G') {
          int count = ScanInts(args, 1, a);
          ReportInvalidParse(line, lineIdx, count, 1);
          int gid = a[0];
          ReportOutOfBounds(line, lineIdx, gid, 0, INT_MAX);
          EventGalaxyCreation(gid);
          continue;
        }
        if (cmd == 'S') {
          int count = ScanInts(args, 2, a);
          ReportInvalidParse(line, lineIdx, count, 2);
          int sid = a[0], gid = a[1];
          ReportOutOfBounds(line, lineIdx, sid, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, gid, 0, INT_MAX);
          EventStarBirth(sid, gid);
          continue;
        }
        if (cmd == 'P') {
          int count = ScanInts(args, 3, a);
          ReportInvalidParse(line, lineIdx, count, 3);
          int pid = a[0], distance = a[1], sid = a[2];
          ReportOutOfBounds(line, lineIdx, pid, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, distance, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, sid, 0, INT_MAX);
          EventPlanetCreation(pid, distance, sid);
          continue;
        }
        if (cmd == 'D') {
          int count = ScanInts(args, 2, a);
          ReportInvalidParse(line, lineIdx, count, 2);
          int sid = a[0], distance = a[1];
          ReportOutOfBounds(line, lineIdx, sid, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, distance, 0, INT_MAX);
          EventStarDeath(sid, distance);
          continue;
        }
        if (cmd == 'O') {
          int count = ScanInts(args, 2, a);
          ReportInvalidParse(line, lineIdx, count, 2);
          int oid = a[0], pid = a[1];
          ReportOutOfBounds(line, lineIdx, oid, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, pid, 0, INT_MAX);
          EventPlanetOrphanCrash(oid, pid);
          continue;
        }
        if (cmd == 'M') {
          int count = ScanInts(args, 2, a);
          ReportInvalidParse(line, lineIdx, count, 2);
          int gid1 = a[0], gid2 = a[1];
          ReportOutOfBounds(line, lineIdx, gid1, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, gid2, 0, INT_MAX);
          EventGalaxyMerge(gid1, gid2);
          continue;
        }
        if (cmd == 'C') {
          int count = ScanInts(args, 3, a);
          ReportInvalidParse(line, lineIdx, count, 3);
          int cid1 = a[0], cid2 = a[1], cid3 = a[2];
          ReportOutOfBounds(line, lineIdx, cid1, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, cid2, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, cid3, 0, INT_MAX);
          EventOrphansClusterCrash(cid1, cid2, cid3);
          continue;
        }
        if (cmd == 'E') {
          EventEndOfWorld();
          continue;
        }
        if (cmd == 'F') {
          int count = ScanInts(args, 2, a);
          ReportInvalidParse(line, lineIdx, count, 2);
          int pid = a[0], distance = a[1];
          ReportOutOfBounds(line, lineIdx, pid, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, distance, 0, INT_MAX);
          EventFindInRange(pid, distance);
          continue;
        }
        if (cmd == 'H') {
          int count = ScanInts(args, 1, a);
          ReportInvalidParse(line, lineIdx, count, 1);
          int sid = a[0];
          ReportOutOfBounds(line, lineIdx, sid, 0, INT_MAX);
          EventPrintSolar(sid);
          continue;
        }
        if (cmd == 'I') {
          int count = ScanInts(args, 1, a);
          ReportInvalidParse(line, lineIdx, count, 1);
          int cid = a[0];
          ReportOutOfBounds(line, lineIdx, cid, 0, INT_MAX);
          EventPrintOrphanCluster(cid);
          continue;
        }
        if (cmd == 'J') {
          int count = ScanInts(args, 1, a);
          ReportInvalidParse(line, lineIdx, count, 1);
          int gid = a[0];
          ReportOutOfBounds(line, lineIdx, gid, 0, INT_MAX);
          EventPrintGalaxy(gid);
          continue;
        }
        if (cmd == 'U') {
          EventPrintUniverse();
          continue;
        }
        System.err.printf("Invalid line %d: %s\n", lineIdx, line);
        System.exit(1);
      }
    } catch (IOException e) {
      System.err.printf("read error\n");
      System.exit(1);
    }
    try {
      inputFile.close();
    } catch (IOException e) {
      System.err.printf("fclose error\n");
      System.exit(1);
    }
  }
}
