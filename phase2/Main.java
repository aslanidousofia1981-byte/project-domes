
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

  static class Galaxy {
    int gid;
    Solar solars;
    Solar ssentinel;
    Planet orphans;
  }

  static class Solar {
    int sid;
    Planet planets;
    Planet psentinel;
    Solar next;
  }

  static class Planet {
    int pid;
    int distance;
    Planet lc;
    Planet rc;
    Planet parent;
  }

  static Galaxy[] Galaxies = new Galaxy[GALAXIES_CAP_N];

  //Universal Hashing
  static int max_id_g = 0;
  static int[] primes_g = {
    5,   7,   11,  13,  17,  19,  23,  29,  31,  37,  41,  43,  47,  53,  59,
    61,  67,  71,  73,  79,  83,  89,  97,  101, 103, 107, 109, 113, 127, 131,
    137, 139, 149, 151, 157, 163, 167, 173, 179, 181, 191, 193, 197, 199, 211,
    223, 227, 229, 233, 239, 241, 251, 257, 263, 269, 271, 277, 281, 283, 293,
    307, 311, 313, 317, 331, 337, 347, 349, 353, 359, 367, 373, 379, 383, 389,
    397, 401, 409, 419, 421, 431, 433, 439, 443, 449, 457, 461, 463, 467, 479,
    487, 491, 499, 503, 509, 521, 523, 541, 547, 557, 563, 569, 571, 577, 587,
    593, 599, 601, 607, 613, 617, 619, 631, 641, 643, 647, 653, 659, 661, 673,
    677, 683, 691, 701, 709, 719, 727, 733, 739, 743, 751, 757, 761, 769, 773,
    787, 797, 809, 811, 821, 823, 827, 829, 839, 853, 857, 859, 863, 877, 881,
    883, 887, 907, 911, 919, 929, 937, 941, 947, 953
  };

  //Helper functions

  static void PlanetPrint(Planet thisPlanet,Planet psentinel){
    if(thisPlanet != psentinel){
      //endodiatetagmenh diataksh:thisPlanet's LC,thisPlanet,thisPlanet's RC
      PlanetPrint(thisPlanet.lc,psentinel);
      System.out.println("  " + thisPlanet.pid + " : " + thisPlanet.distance);
      PlanetPrint(thisPlanet.rc,psentinel);
    }
  }

  static Planet PlanetFind(Planet thisPlanet,Planet psentinel,int pid){
    if(thisPlanet != psentinel){
      if(thisPlanet.pid == pid){ //an o thisPlanet einai o planhths poy psaxnoyme
        return thisPlanet;
      }else{ //an o thisPlanet den einai o planhths poy psaxnoyme:
        Planet foundPlanet;
        foundPlanet = PlanetFind(thisPlanet.lc,psentinel,pid); //psaxnoyme toys planhtes sta left toy thisPlanet
        if(foundPlanet != null){
          return foundPlanet;
        }else{
          foundPlanet = PlanetFind(thisPlanet.rc,psentinel, pid); //psaxnoyme toys planhtes sta right toy thisPlanet
          return foundPlanet;
        }
      }
    }else{
      return null;
    }
  }

  static void OrphanInsert(Planet newOrphanPlanet,Galaxy thisGalaxy){
    //Insert:Ask 1 Seira Ask 3
    Planet[] orphanPlanets = new Planet[1000]; //pinakas poy pername toys hdh orfanous planhtes toys dentroy
                                               //gia na toys pairnoume me thn seira mexri na vroyme ayton poy exei eleythero LC/RC gia na valoyme ton neo orfano planhth
    int checkingStart = 0; //apo to checkingStart pairnoyme ton epomeno planhth poy tha elenksoyme gia eleythero LC/RC 
    int checkingEnd = 0; //sto checkingEnd pername kathe planhth toy dentroy poy prepei na elenksoyme
    orphanPlanets[checkingEnd++] = thisGalaxy.orphans; //pername prwta thn riza toy dentroy
    while(checkingStart < checkingEnd){
      Planet currentOrphanPlanet = orphanPlanets[checkingStart++]; //pairnoyme ton epomeno planhth gia na elenksoyme an exei eleythero LC/RC

      if(checkingEnd + 2 > orphanPlanets.length){ //an h potential prosthesh LC kai RC (+2) ston pinaka orphanPlanets odhgei sto na gemisei o pinakas
        Planet[] newOrphanPlanets = new Planet[orphanPlanets.length * 2];  //tote ftiaxnoyme neo pinaka newOrphanPlanets me diplasio megethos
        for(int i=0;i<checkingEnd;i++){
          newOrphanPlanets[i] = orphanPlanets[i]; //kai pairname ston neo pinaka toys orfanous planhtes poy eixame hdh ston prohgoymeno pinaka
        }
        orphanPlanets = newOrphanPlanets;
      }

      if(currentOrphanPlanet.lc == null){  //an exei eleythero LC vazoyme ekei ton neo orfano planhth
        currentOrphanPlanet.lc = newOrphanPlanet;
        break;
      }else{
        orphanPlanets[checkingEnd++] = currentOrphanPlanet.lc; //an den exei eleythero LC,pername to LC ston pinaka gia na elenksoyme an ekeinos exei eleythero LC/RC 
      }
      if(currentOrphanPlanet.rc == null){  //an exei eleythero RC vazoyme ekei ton neo orfano planhth
        currentOrphanPlanet.rc = newOrphanPlanet;
        break;
      }else{
        orphanPlanets[checkingEnd++] = currentOrphanPlanet.rc;  //an den exei eleythero RC,pername to RC ston pinaka gia na elenksoyme an ekeinos exei eleythero LC/RC 
      }
    }
  }

  static boolean isFirstOrphan;
  static void OrphanPrint(Planet thisOrphanPlanet){
    if(thisOrphanPlanet != null){
      //endodiatetagmenh diataksh:thisOrphanPlanet's LC,thisOrphanPlanet,thisOrphanPlanet's RC
      OrphanPrint(thisOrphanPlanet.lc);
      if(!isFirstOrphan){
        System.out.print(", "); 
      }
      System.out.print(thisOrphanPlanet.pid);  //thisOrphanPlanet.pid = oid
      isFirstOrphan = false;
      OrphanPrint(thisOrphanPlanet.rc);
    }
  }

  static Planet OrphanFind(Planet thisPlanet,int oid){
    if(thisPlanet != null){
      if(thisPlanet.pid == oid){  //an o thisPlanet einai o orfanos planhths poy psaxnoyme
        return thisPlanet;
      }else{  //an o thisPlanet den einai o orfanos planhths poy psaxnoyme:
        Planet foundOrphanPlanet = OrphanFind(thisPlanet.lc,oid); //psaxnoyme toys orfanous planhtes sta left toy thisPlanet
        if(foundOrphanPlanet != null){ 
          return foundOrphanPlanet;
        }else{
          foundOrphanPlanet = OrphanFind(thisPlanet.rc,oid); //psaxnoyme toys orfanous planhtes sta right toy thisPlanet
          return foundOrphanPlanet;
        }
      }
    }else{
      return null;
    }
  }

  static int currentGalaxy;

  static void EventBigBang() {
    DebugPrint("B\n");
    
    for(int i=0;i<GALAXIES_CAP_N;i++){ //arxikopoihsh tou pinaka twn 1024 galaxiwn
      Galaxies[i] = new Galaxy();
      Galaxies[i].gid = Integer.MAX_VALUE;
      Galaxies[i].solars = null;
      Galaxies[i].ssentinel = null;
      Galaxies[i].orphans = null;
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
      newGalaxySolarsSsentinel.psentinel = null;
      newGalaxySolarsSsentinel.next = null;

      newGalaxy.solars = newGalaxySolarsSsentinel; 
      newGalaxy.ssentinel = newGalaxySolarsSsentinel;

      newGalaxy.orphans = null; //adeio dentro twn orfanwn planhtwn toy sygkekrimenou galaxia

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

      Planet newPlanet = new Planet(); //adeio dentro planhtwn toy solar system sid
      newPlanet.pid = Integer.MAX_VALUE;
      newPlanet.distance = Integer.MAX_VALUE;
      newPlanet.lc = null;
      newPlanet.rc = null;
      newPlanet.parent = null;

      thisSolar.planets = newPlanet;
      thisSolar.psentinel = newPlanet;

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
      Planet newPlanet = new Planet(); //neos planhths pid to be added sto dentro planhtwn toy solar system sid
      newPlanet.pid = pid;
      newPlanet.distance = distance;

      newPlanet.lc = thisSolar.psentinel;
      newPlanet.rc = thisSolar.psentinel;
      newPlanet.parent = thisSolar.psentinel;
      if(thisSolar.planets == thisSolar.psentinel){ //an to dentro einai adeio,o neos planhths ginetai h riza toy dentroy
        thisSolar.planets = newPlanet;
      }else{ //an to dentro den einai adeio,o neos planhths paei sthn thesh toy dentroy pou prepei me vash to distance kai syndeetai me ton parent toy
        Planet parentOfNewPlanet = thisSolar.psentinel;
        Planet currentPlanet = thisSolar.planets;
        while(currentPlanet != thisSolar.psentinel){
          parentOfNewPlanet = currentPlanet;
          if(distance<currentPlanet.distance){
            currentPlanet = currentPlanet.lc;
          }else{
            currentPlanet = currentPlanet.rc;
          }
        }
        newPlanet.parent = parentOfNewPlanet;
        if(distance<parentOfNewPlanet.distance){
          parentOfNewPlanet.lc = newPlanet;
        }else{
          parentOfNewPlanet.rc = newPlanet;
        }
      }
    }

    System.out.println("P " + pid + " " + distance + " " + sid);
    if(thisSolar != null){
      PlanetPrint(thisSolar.planets,thisSolar.psentinel);
    }
    System.out.println("DONE");
  }

  static void EventStarDeath(int sid, int distance) {
    DebugPrint("D %d %d\n", sid, distance);

    //entopismos tou solar system kai tou galaxia toy:
    Solar thisSolar = null; //solar system pou tha diagrafei
    Galaxy thisGalaxy = null; //galaxias toy solar system pou tha diagrafei
    Solar previousSolar = null; //to prohgoymeno solar system apo ayto poy tha diagrafei
    for(int i=0;i<currentGalaxy;i++){
      Solar currentSolar = Galaxies[i].solars;
      previousSolar = null;
      while(currentSolar != null && currentSolar != Galaxies[i].ssentinel){
        if(currentSolar.sid == sid){
          thisSolar = currentSolar;
          thisGalaxy = Galaxies[i];
          break;
        }
        previousSolar = currentSolar;
        currentSolar = currentSolar.next;
      }
      if(thisSolar != null)break;
    }

    if(thisSolar != null && thisGalaxy != null){

      //metadiatetagmenh diasxish:thisPlanet's LC,thisPlanet's RC,thisPlanet
      Planet currentPlanet = thisSolar.planets;
      while(currentPlanet != thisSolar.psentinel){
        if(currentPlanet.lc != thisSolar.psentinel){ //otan to LC toy currentPlanet den einai fyllo synexizoyme
          currentPlanet = currentPlanet.lc;
        }else if(currentPlanet.rc != thisSolar.psentinel){ //otan to RC toy currentPlanet den einai fyllo synexizoyme
          currentPlanet = currentPlanet.rc;
        }else{ //otan to currentPlanet einai fyllo toy dentroy:
          Planet parentOfDeletedPlanet = currentPlanet.parent; //kratame ton gonio
          if(parentOfDeletedPlanet != null && parentOfDeletedPlanet != thisSolar.psentinel){
            if(parentOfDeletedPlanet.lc == currentPlanet){ //kovoyme to LC apo ton gonio
              parentOfDeletedPlanet.lc = thisSolar.psentinel; 
            }else if(parentOfDeletedPlanet.rc == currentPlanet){ //kovoyme to RC apo ton gonio
              parentOfDeletedPlanet.rc = thisSolar.psentinel; 
            }
          }
          //oi planhtes eite diagrafontai eite metaferontai se dentro orfanwn planhtwn 
          //ara ta lc,rc k parent den xreiazontai pleon
          currentPlanet.lc = null; 
          currentPlanet.rc = null; 
          currentPlanet.parent = null;

          if(currentPlanet.distance>=distance){ //metafora twn planhtwn (toy dentroy planhtwn) poy exoyn megalitero distance sto dentro orfanwn planhtwn:
            currentPlanet.distance = 0;
            if(thisGalaxy.orphans == null){ //an to dentro twn orfanwn planhtwn toy galaxia einai adeio:
              thisGalaxy.orphans = currentPlanet;
            }else{  //an to dentro twn orfanwn planhtwn toy galaxia den einai adeio:
              OrphanInsert(currentPlanet,thisGalaxy);
            }
          }else{ //diagrafh twn planhtwn (toy dentroy planhtwn) poy exoyn mikrotero distance 
            currentPlanet.pid = Integer.MAX_VALUE;
            currentPlanet.distance = Integer.MAX_VALUE;
          }

          currentPlanet = parentOfDeletedPlanet; //synexizei h metadiatetagmenh
        }
      }

      //diagrafh toy solar system apo thn lista twn solar systems
      thisSolar.planets = null;
      thisSolar.psentinel = null;

      if(previousSolar == null){ //an to solar system poy diagrafete htan to prwto sthn lista twn solar systems
        thisGalaxy.solars = thisSolar.next;
        if(thisGalaxy.solars == thisGalaxy.ssentinel){
          thisGalaxy.ssentinel.next = null;
        }
      }else{ //an to solar system poy diagrafete den htan to prwto sthn lista twn solar systems
        previousSolar.next = thisSolar.next; 
        if(thisSolar.next == thisGalaxy.ssentinel){ //an to solar system poy diagrafete htan to teleytaio ths listas twn solar systems
          thisGalaxy.ssentinel.next = previousSolar;
        }
      }

      thisSolar.next = null;
    }

    System.out.println("D " + sid + " " + distance);
    System.out.print("  Solars = ");
    if(thisGalaxy != null){
      Solar currentSolar = thisGalaxy.solars;
      boolean isFirstSolar = true;
      while(currentSolar != null && currentSolar != thisGalaxy.ssentinel){
        if(!isFirstSolar){
          System.out.print(", ");
        }
        System.out.print(currentSolar.sid);
        isFirstSolar = false; 
        currentSolar = currentSolar.next;
      }
    }
    System.out.println();
    System.out.print("  Orphans = ");
    if(thisGalaxy != null){
      isFirstOrphan = true;
      OrphanPrint(thisGalaxy.orphans);
    }
    System.out.println();
    System.out.println("DONE");
  }

  static void EventPlanetOrphanCrash(int oid, int pid) {
    DebugPrint("O %d %d\n", oid, pid);

    Planet thisDeletedOrphanPlanet = null;
    Galaxy thisGalaxy = null;
    for(int i=0;i<currentGalaxy;i++){
      thisDeletedOrphanPlanet = OrphanFind(Galaxies[i].orphans,oid);
      if(thisDeletedOrphanPlanet != null){
        thisGalaxy = Galaxies[i];
        break;
      }
    }
    Planet thisDeletedPlanet = null;
    Solar thisSolar = null;
    for(int i=0;i<currentGalaxy;i++){
      Solar currentSolar = Galaxies[i].solars;
      while(currentSolar != null && currentSolar != Galaxies[i].ssentinel){
        thisDeletedPlanet = PlanetFind(currentSolar.planets,currentSolar.psentinel,pid);
        if(thisDeletedPlanet != null){
          thisSolar = currentSolar;
          break;
        }
        currentSolar = currentSolar.next;
      }
      if(thisDeletedPlanet != null)break;
    }

    //diagrafh toy orfanou planhth oid apo to dentro orfanwn planhtwn toy galaxia
    if(thisDeletedOrphanPlanet != null && thisGalaxy != null){
      //diagrafh toy orfanou planhth oid kai metafora toy teleytaiou orfanou planhth sthn thesh toy sto dentro:

      Planet[] orphanPlanets = new Planet[1000];
      int checkingStart = 0;
      int checkingEnd = 0;
      orphanPlanets[checkingEnd++] = thisGalaxy.orphans;

      Planet lastOrphan = null; //teleytaios orfanos planhths
      Planet parentOfLastOrphan = null;  //parent toy teleytaioy orfanoy planhth

      while(checkingStart < checkingEnd){  //pername apo olo to dentro orfanwn planhtwn mexri na vroyme ton teleytaio orfano planhth kai ton parent toy
        Planet currentOrphanPlanet = orphanPlanets[checkingStart++];
        lastOrphan = currentOrphanPlanet;

        if(checkingEnd + 2 > orphanPlanets.length){
          Planet[] newOrphanPlanets = new Planet[orphanPlanets.length * 2];
          for(int i=0;i<checkingEnd;i++){
            newOrphanPlanets[i] = orphanPlanets[i];
          }
          orphanPlanets = newOrphanPlanets;
        }

        if(currentOrphanPlanet.lc != null){  //an o current orfanos planhths exei LC:
          orphanPlanets[checkingEnd++] = currentOrphanPlanet.lc;  //pername to LC ston pinaka gia elegxo
          parentOfLastOrphan = currentOrphanPlanet;  //kai kratame ton parent toy LC gia thn periptwsh poy o LC einai o teleytaios orfanos planhths
        }
        if(currentOrphanPlanet.rc != null){  //an o current orfanos planhths exei RC:
          orphanPlanets[checkingEnd++] = currentOrphanPlanet.rc;  //pername to RC ston pinaka gia elegxo
          parentOfLastOrphan = currentOrphanPlanet;  //kai kratame ton parent toy RC gia thn periptwsh poy o RC einai o teleytaios orfanos planhths
       }
      }

      if(thisGalaxy.orphans == lastOrphan){ //an h riza toy dentroy twn orfanwn planhtwn einai o teleytaios planhths tote teleytaios planhths kai planhths poy diagrafete einai o idios planhths
        thisGalaxy.orphans = null;  //kai to dentro menei adeio
      }else{  //an h riza toy dentroy twn orfanwn planhtwn den einai o teleytaios planhths tote teleytaios planhths kai planhths poy diagrafete einai diaforetikoi planhtes
        thisDeletedOrphanPlanet.pid = lastOrphan.pid;  //kai o teleytaios orfanos planhths metaferete sthn thesh toy planhth poy diagrafete
        if(parentOfLastOrphan.lc == lastOrphan){  //an o teleytaios orfanos planhths htan LC toy parent
          parentOfLastOrphan.lc = null;  //pleon den einai LC toy parent
        }else{  //an o teleytaios orfanos planhths htan RC toy parent
          parentOfLastOrphan.rc = null;  //pleon den einai RC toy parent
        }
      }
      lastOrphan.pid = Integer.MAX_VALUE;
      lastOrphan.distance = Integer.MAX_VALUE;
      lastOrphan.lc = null;
      lastOrphan.rc = null;
      lastOrphan.parent = null;
    }

    //diagrafh toy planhth pid apo to dentro planhtwn toy solar system
    if(thisDeletedPlanet != null && thisSolar != null){

      //otan o planhths poy diagrafete exei kai LC kai RC
      if(thisDeletedPlanet.lc != thisSolar.psentinel && thisDeletedPlanet.rc != thisSolar.psentinel){ 
        //antikatastaths toy einai o mikroteros(LC) apo toys megalyteroys(RC)
        //(gia na synexisei na leitoyrgei swsta to dyadiko dentro planhtvn me vash to distance)
        Planet replacementPlanet = thisDeletedPlanet.rc;
        while(replacementPlanet.lc != thisSolar.psentinel){
          replacementPlanet = replacementPlanet.lc;
        }
        thisDeletedPlanet.pid = replacementPlanet.pid;
        thisDeletedPlanet.distance = replacementPlanet.distance;

        thisDeletedPlanet = replacementPlanet;
      }

      //otan o planhths poy diagrafete exei eite LC eite RC eite den exei
      Planet parent = thisDeletedPlanet.parent;
      Planet child;
      if(thisDeletedPlanet.lc != thisSolar.psentinel){  //exei LC
        child = thisDeletedPlanet.lc;
      }else if(thisDeletedPlanet.rc != thisSolar.psentinel){  //exei RC
        child = thisDeletedPlanet.rc;
      }else{  //den exei
        child = thisSolar.psentinel;
      }

      if(child != thisSolar.psentinel){  //enwsh child me parent
        child.parent = parent;
      }

      if(parent.lc == thisDeletedPlanet){  //enwsh parent me LC
        parent.lc = child;
      }else if(parent.rc == thisDeletedPlanet){  //enwsh parent me RC
        parent.rc = child;
      }else{  
        thisSolar.planets = child;  //se periptwsh poy diagrafei h riza 
      }

      thisDeletedPlanet.pid = Integer.MAX_VALUE;
      thisDeletedPlanet.distance = Integer.MAX_VALUE;
      thisDeletedPlanet.lc = null;
      thisDeletedPlanet.rc = null;
      thisDeletedPlanet.parent = null;
    }

    System.out.println("O " + oid + " " + pid);
    System.out.println("  Planets = ");
    if(thisSolar != null){
      PlanetPrint(thisSolar.planets,thisSolar.psentinel);
    }
    System.out.print("  Orphans = ");
    if(thisGalaxy != null){
      isFirstOrphan = true;
      OrphanPrint(thisGalaxy.orphans);
    }
    System.out.println();
    System.out.println("DONE");
  }

  static void EventLookupPlanet(int pid) {
    DebugPrint("L %d\n", pid);

    Galaxy foundGalaxy = null;
    Solar foundSolar = null;
    Planet foundPlanet = null;
    for(int i=0;i<currentGalaxy;i++){
      Solar currentSolar = Galaxies[i].solars;
      while(currentSolar != null && currentSolar != Galaxies[i].ssentinel){
        foundPlanet = PlanetFind(currentSolar.planets,currentSolar.psentinel,pid); //psaxnoyme ton planhth pid sta solar systems twn galaxiwn
        if(foundPlanet != null){
          foundGalaxy = Galaxies[i];
          foundSolar = currentSolar;
          break;
        }
        currentSolar = currentSolar.next;
      }
      if(foundPlanet != null)break; 
    }

    System.out.println("L " + pid);
    if(foundPlanet != null){
      System.out.println("  " + foundGalaxy.gid + " : " + foundSolar.sid + " : " + foundPlanet.distance);
    }
    System.out.println("DONE");
  }

  static void EventLookupOrphanPlanet(int oid) {
    DebugPrint("K %d\n", oid);

    Galaxy foundGalaxy = null;
    Planet foundOrphanPlanet = null;
    for(int i=0;i<currentGalaxy;i++){
      foundOrphanPlanet = OrphanFind(Galaxies[i].orphans,oid); //psaxnoyme ton orfano planhth oid stoys galaxies
      if(foundOrphanPlanet != null){
        foundGalaxy = Galaxies[i];
        break;
      }
    }

    System.out.println("K " + oid);
    if(foundGalaxy != null){
      System.out.println("  " + foundGalaxy.gid);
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
      PlanetPrint(thisSolar.planets,thisSolar.psentinel);
    } 
    System.out.println("DONE");
  }

  static void EventPrintOrphans(int gid) {
    DebugPrint("I %d\n", gid);

    Galaxy thisGalaxy = null;
    for(int i=0;i<currentGalaxy;i++){
      if(Galaxies[i].gid == gid){
        thisGalaxy = Galaxies[i];
      }
    }

    System.out.println("I " + gid);
    System.out.print("  Orphans = ");
    if(thisGalaxy != null){
      isFirstOrphan = true;
      OrphanPrint(thisGalaxy.orphans);
    }
    System.out.println();
    System.out.println("DONE");
  }

  static void EventPrintGalaxy(int gid) {
    DebugPrint("J %d\n", gid);

    Galaxy thisGalaxy = null;
    for(int i=0;i<currentGalaxy;i++){
      if(Galaxies[i].gid == gid){
        thisGalaxy = Galaxies[i];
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
    System.out.println("  Orphan Planets = ");
    if(thisGalaxy != null){
      EventPrintOrphans(gid);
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

  static void EventEndOfWorld() {
    DebugPrint("E\n");

    for(int i=0;i<currentGalaxy;i++){
      Galaxy thisGalaxy = Galaxies[i];

      //diagrafh olwn twn solar systems gia kathe galaxia:

      Solar currentSolar = thisGalaxy.solars;
      while(currentSolar != null && currentSolar != thisGalaxy.ssentinel){
        Solar nextSolar = currentSolar.next;

        //akrivws opws to event D
        Planet currentPlanet = currentSolar.planets;
        while(currentPlanet != null && currentPlanet != currentSolar.psentinel){
          if(currentPlanet.lc != currentSolar.psentinel){
            currentPlanet = currentPlanet.lc;
          }else if(currentPlanet.rc != currentSolar.psentinel){
            currentPlanet = currentPlanet.rc;
          }else{
            Planet parentOfDeletedPlanet = currentPlanet.parent;
            if(parentOfDeletedPlanet != null && parentOfDeletedPlanet != currentSolar.psentinel){
              if(parentOfDeletedPlanet.lc == currentPlanet){
                parentOfDeletedPlanet.lc = currentSolar.psentinel;
              }else if(parentOfDeletedPlanet.rc == currentPlanet){
                parentOfDeletedPlanet.rc = currentSolar.psentinel;
              }
            }

            //diagrafh olwn twn planhtwn toy dentroy planhtwn toy solar system
            currentPlanet.pid = Integer.MAX_VALUE;
            currentPlanet.distance = Integer.MAX_VALUE;
            currentPlanet.lc = null;
            currentPlanet.rc = null;
            currentPlanet.parent = null;

            currentPlanet = parentOfDeletedPlanet;
          }
        }

        //diagrafh toy dentroy planhtwn toy solar system
        if(currentSolar.psentinel != null){
          currentSolar.psentinel.pid = Integer.MAX_VALUE;
          currentSolar.psentinel.distance = Integer.MAX_VALUE;
          currentSolar.psentinel.lc = null;
          currentSolar.psentinel.rc = null;
          currentSolar.psentinel.parent = null;
        }

        //diagrafh toy solar system
        currentSolar.sid = Integer.MAX_VALUE;
        currentSolar.planets = null;
        currentSolar.psentinel = null;
        currentSolar.next = null;

        currentSolar = nextSolar;
      }

      //diagrafh ths listas twn solar system
      if(thisGalaxy.ssentinel != null){
        thisGalaxy.ssentinel.sid = Integer.MAX_VALUE;
        thisGalaxy.ssentinel.planets = null;
        thisGalaxy.ssentinel.psentinel = null;
        thisGalaxy.ssentinel.next = null;
      }

      //diagrafh olwn twn orfanwn planhtwn gia kathe galaxia:

      if(thisGalaxy.orphans != null){

        //akrivws opws to event O
        Planet[] orphanPlanets = new Planet[1000];
        int checkingStart = 0;
        int checkingEnd = 0;
        orphanPlanets[checkingEnd++] = thisGalaxy.orphans;
        while(checkingStart < checkingEnd){
          Planet currentOrphan = orphanPlanets[checkingStart++];
          if(checkingEnd + 2 > orphanPlanets.length){
            Planet[] newOrphanPlanets = new Planet[orphanPlanets.length * 2];
            for(int j=0;j<checkingEnd;j++){
              newOrphanPlanets[j] = orphanPlanets[j];
            }
            orphanPlanets = newOrphanPlanets;
          }
          if(currentOrphan.lc != null){
            orphanPlanets[checkingEnd++] = currentOrphan.lc;
          }
          if(currentOrphan.rc != null){
            orphanPlanets[checkingEnd++] = currentOrphan.rc;
          }

          //diagrafh twn orfanwn planhtwn kai toy dentroy orfanwn planhtwn
          currentOrphan.pid = Integer.MAX_VALUE;
          currentOrphan.distance = Integer.MAX_VALUE;
          currentOrphan.lc = null;
          currentOrphan.rc = null;
          currentOrphan.parent = null;
        }
      }

      //diagrafh kathe galaxia:
      thisGalaxy.gid = Integer.MAX_VALUE;
      thisGalaxy.solars = null;
      thisGalaxy.ssentinel = null;
      thisGalaxy.orphans = null;
    }

    currentGalaxy = 0;
    System.out.println("E DONE");
  }

  static void EventBinaryStarCreation(int sid1, int distance, int sid2,
                                      int sid3) {
    DebugPrint("C %d %d %d %d\n", sid1, distance, sid2, sid3);
    // TODO: Student Implementation (Bonus)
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
    int[] a = new int[4]; // parsed arguments
    try {
      String line;
      for (int lineIdx = 1; (line = inputFile.readLine()) != null;
           ++lineIdx) { // Read next line from input file
        line = TrimLine(line);
        if (IsEmptyLine(line)) {
          continue; // Skip empty lines
        }
        char cmd = line.charAt(0);
        String args = line.substring(1);
        if (cmd == '#') {
          continue; // Skip comment lines
        }
        if (cmd == '3') { // MAX_ID (for Bonus 2)
          int count = ScanInts(args, 1, a);
          ReportInvalidParse(line, lineIdx, count, 1);
          max_id_g = a[0];
          ReportOutOfBounds(line, lineIdx, max_id_g, 0, INT_MAX);
          DebugPrint("3 %d\n", max_id_g);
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
        if (cmd == 'L') {
          int count = ScanInts(args, 1, a);
          ReportInvalidParse(line, lineIdx, count, 1);
          int pid = a[0];
          ReportOutOfBounds(line, lineIdx, pid, 0, INT_MAX);
          EventLookupPlanet(pid);
          continue;
        }
        if (cmd == 'K') {
          int count = ScanInts(args, 1, a);
          ReportInvalidParse(line, lineIdx, count, 1);
          int oid = a[0];
          ReportOutOfBounds(line, lineIdx, oid, 0, INT_MAX);
          EventLookupOrphanPlanet(oid);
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
          int gid = a[0];
          ReportOutOfBounds(line, lineIdx, gid, 0, INT_MAX);
          EventPrintOrphans(gid);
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
        if (cmd == 'E') {
          EventEndOfWorld();
          continue;
        }
        if (cmd == 'C') {
          int count = ScanInts(args, 4, a);
          ReportInvalidParse(line, lineIdx, count, 4);
          int sid1 = a[0], distance = a[1], sid2 = a[2], sid3 = a[3];
          ReportOutOfBounds(line, lineIdx, sid1, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, distance, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, sid2, 0, INT_MAX);
          ReportOutOfBounds(line, lineIdx, sid3, 0, INT_MAX);
          EventBinaryStarCreation(sid1, distance, sid2, sid3);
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
