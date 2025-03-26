package ch.epfl.rechor.journey;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ch.epfl.rechor.journey.PackedCriteria;
import ch.epfl.rechor.journey.ParetoFront;

public class MyParetoFront_BuilderTest {
    /* 
    @Test
    void testAdd() {
        ParetoFront.Builder builder = new ParetoFront.Builder();

        // tuple 1: (8h00, 3)
        builder.add(PackedCriteria.pack(8 * 60, 3, 0));
        assertEquals(1, builder.build().size());
        assertArrayEquals(new long[]{PackedCriteria.pack(8 * 60, 3, 0)}, builder.getFrontier());

        //  tuple 2: (8h00, 4) - doit étre dominer par le tuple 1
        builder.add(PackedCriteria.pack(8 * 60, 4, 0));
        assertEquals(1, builder.build().size());
        assertArrayEquals(new long[]{PackedCriteria.pack(8 * 60, 3, 0)}, builder.getFrontier());

        //  tuple 6: (8h04, 1)
        builder.add(PackedCriteria.pack(8 * 60 + 4, 1, 0));
        assertEquals(2, builder.build().size());
        assertArrayEquals(new long[]{PackedCriteria.pack(8 * 60, 3, 0), PackedCriteria.pack(8 * 60 + 4, 1, 0)}, builder.getFrontier());

        //  tuple 3: (8h01, 2)
        builder.add(PackedCriteria.pack(8 * 60 + 1, 2, 0));
        assertEquals(3, builder.build().size());
        assertArrayEquals(new long[]{PackedCriteria.pack(8 * 60, 3, 0), PackedCriteria.pack(8 * 60 + 1, 2, 0), PackedCriteria.pack(8 * 60 + 4, 1, 0)}, builder.getFrontier());

        //  tuple 4: (8h02, 1) - doit dominer le tuple 6
        builder.add(PackedCriteria.pack(8 * 60 + 2, 1, 0));
        assertEquals(3, builder.build().size());
        assertArrayEquals(new long[]{PackedCriteria.pack(8 * 60, 3, 0), PackedCriteria.pack(8 * 60 + 1, 2, 0), PackedCriteria.pack(8 * 60 + 2, 1, 0)}, builder.getFrontier());

        //  tuple 5: (8h03, 0)
        builder.add(PackedCriteria.pack(8 * 60 + 3, 0, 0));
        assertEquals(4, builder.build().size());
        assertArrayEquals(new long[]{PackedCriteria.pack(8 * 60, 3, 0), PackedCriteria.pack(8 * 60 + 1, 2, 0), PackedCriteria.pack(8 * 60 + 2, 1, 0), PackedCriteria.pack(8 * 60 + 3, 0, 0)}, builder.getFrontier());
    } */

    @Test
    void debugTest() {
        ParetoFront.Builder builder = new ParetoFront.Builder();
        System.out.println(builder);


        builder.add(PackedCriteria.pack(8 * 60, 3, 0)); // 1
        System.out.println(builder);

        builder.add(PackedCriteria.pack(8 * 60, 4, 0)); // 2
        System.out.println(builder);

        builder.add(PackedCriteria.pack(8 * 60 + 4, 1, 0));// 6
        System.out.println(builder);

        builder.add(PackedCriteria.pack(8 * 60 + 1, 2, 0)); // 3
        System.out.println(builder);

        builder.add(PackedCriteria.pack(8 * 60 + 2, 1, 0));// 4
        System.out.println(builder);

        builder.add(PackedCriteria.pack(8 * 60 + 3, 0, 0)); // 5
        System.out.println(builder);

    }

    @Test
    void debugTest2(){
        ParetoFront.Builder builder = new ParetoFront.Builder();
        builder.add(7044810873084313600L).add(7057828420742283264L); // (12h07, 31h48, 42), (12h01, 16h51, 14)

        System.out.println(builder);

        builder.add(5954603840983531520L); // (20h11, 21h37, 37) qui va dominer (12h07, 31h48, 42)
        
        System.out.println(builder); // on devrait obtenir (12h01, 16h51, 14) (20h11, 21h37, 37)

    }

    /* 
    @Test
    void testAddnoPacked() {
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();
        builder1.add(PackedCriteria.pack(8 * 60, 3, 0));
        builder2.add(8*60,3,0);
        assertArrayEquals(builder1.getFrontier(), builder2.getFrontier());

    } */

    /* 
    @Test
    void testAddAll(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();

        builder1.add(PackedCriteria.pack(8 * 60, 3, 0));
        builder1.add(PackedCriteria.pack(8 * 60, 4, 0));
        builder1.add(PackedCriteria.pack(8 * 60 + 4, 1, 0));

        builder2.add(PackedCriteria.pack(8 * 60 + 1, 2, 0));
        builder2.add(PackedCriteria.pack(8 * 60 + 2, 1, 0));
        builder2.add(PackedCriteria.pack(8 * 60 + 3, 0, 0));

        builder1.addAll(builder2);

        assertArrayEquals(new long[]{
            PackedCriteria.pack(8 * 60, 3, 0), 
            PackedCriteria.pack(8 * 60 + 1, 2, 0), 
            PackedCriteria.pack(8 * 60 + 2, 1, 0), 
            PackedCriteria.pack(8 * 60 + 3, 0, 0)}, 
            builder1.getFrontier());
    } */

    /* 
    @Test
    void TestAddTupleGetDominated(){
        ParetoFront.Builder builder = new ParetoFront.Builder();

        
        builder.add(PackedCriteria.withDepMins(PackedCriteria.pack(9*60, 2, 0), 8*60)); //1 (8h00, 9h00, 2)
        assertArrayEquals(new long[]{PackedCriteria.withDepMins(PackedCriteria.pack(9*60, 2, 0), 8*60)}, builder.getFrontier());
        System.out.println(builder);

        builder.add(PackedCriteria.withDepMins(PackedCriteria.pack(9*60, 1, 0), 8*60+5)); //2 (8h05, 9h00. 1) domine 1
        assertArrayEquals(new long[]{PackedCriteria.withDepMins(PackedCriteria.pack(9*60, 1, 0), 8*60+5)}, builder.getFrontier());
        System.out.println(builder);
    } */

    @Test
    void TestFullyDominateOneTuple() {
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();
        
        builder1.add(PackedCriteria.pack(8 * 60 + 2, 1, 0)); // (na, 8h02, 1)
        
        builder2.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 1 , 0, 0), 8*60)); // (8h00 ,8h01, 0)
        System.out.println(builder1);
        System.out.println(builder2);
        assertTrue(builder2.fullyDominates(builder1, 8 * 60)); // this (8h00 ,8h01, 0) domine that (8h00, 8h02, 1)
    }

    @Test
    void TestFullyDominateAndAdd(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();
        
        builder1
        .add(PackedCriteria.pack(8 * 60 + 5, 7, 0)) // 1.1 (na, 8h05, 7) se fait dominer par 2.1
        .add(PackedCriteria.pack(8 * 60 + 6, 6, 0)) // 1.2 (na, 8h06, 6) se fait dominer par 2.1
        .add(PackedCriteria.pack(8 * 60 + 7, 5, 0)) // 1.3 (na, 8h07, 5) se fait dominer par 2.2
        ; 
        
        builder2
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 5 , 6, 0), 8*60)) // 2.1 (8h00 ,8h05, 6) 
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 6 , 5, 0), 8*60));  // 2.2 (8h00 ,8h06, 5) 
        
        assertTrue(builder2.fullyDominates(builder1, 8 * 60));  

        builder1.add(PackedCriteria.pack(8 * 60, 10, 0)); // 1.4 (na, 8h00, 10)  

        // 1.4 ne peut pas se faire dominer par un tuple dans this builder2 car il est meilleur en heure d'arriver mais pire en changement
        assertFalse(builder2.fullyDominates(builder1, 8 * 60)); 
    }

    /* 
    @Test
    void TestArrayEqualsAndDominate(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();

        builder1
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 8 , 9, 0), 8*60+1)) // 1,1 (8h01 ,8h08, 9)
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 6 , 6, 0), 8*60+4)) // 1.2 (8h04 ,8h06, 6)
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 7 , 2, 0), 8*60+2)); // 1.3 (8h02 ,8h07, 2) domine 2.3
        builder2
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 6 , 10, 0), 8*60+3)) // 2.1 (8h03 ,8h06, 10)
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 5 , 9, 0), 8*60+4)) // 2.2 (8h04 ,8h05, 9) domine 2.1 et 1.1
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 7 , 3, 0), 8*60+2)); // 2.3 (8h02 ,8h07, 3)

        builder1.addAll(builder2); 
        // on obtient pour builder1 :  2.2 (8h04 ,8h05, 9),  1.2 (8h04 ,8h06, 6), 1.3 (8h02 ,8h07, 2)
        // builder 2 lui rest       : 2.2 (8h04 ,8h05, 9), 2.3 (8h02 ,8h07, 3)

        System.out.println(builder1);
        System.out.println(builder2);
        assertArrayEquals(new long[]{
            PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 5 , 9, 0), 8*60+4), // 2.2 (8h04 ,8h05, 9)
            PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 6 , 6, 0), 8*60+4), // 1.2 (8h04 ,8h06, 6) 
            PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 7 , 2, 0), 8*60+2), //  1.3 (8h02 ,8h07, 3)
        }, 
            builder1.getFrontier());

        // pour chaque tuple dans that builder 1 ne se font pas tous dominer par au moins un tuple dans this builder 2 
        // car le tuple 1.2 même reduit à (8h00, 8h06, 6) il ne se fait pas dominer par le changement de 2.2 et pas par l'heure d'arrive de 2.3
        assertFalse(builder2.fullyDominates(builder1, 8 * 60)); 
    } */

    /* 
    @Test
    void testLexical(){
        ParetoFront.Builder builder = new ParetoFront.Builder();

        builder
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 6 , 6, 0), 8*60+4)) // 1.2 (8h04 ,8h06, 6)
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 7 , 3, 0), 8*60+2)) // 1.3 (8h02 ,8h07, 3)
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 5 , 9, 0), 8*60+4)); // 2.2 (8h04 ,8h05, 9)
        
        System.out.println(builder);

        assertArrayEquals(new long[]{
            PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 5 , 9, 0), 8*60+4), // 2.2 (8h04 ,8h05, 9)
            PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 6 , 6, 0), 8*60+4), // 1.2 (8h04 ,8h06, 6) 
            PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 7 , 3, 0), 8*60+2), //  1.3 (8h02 ,8h07, 3)
        }, 
            builder.getFrontier());
    } */


    @Test
    void TestFullyDominateEmpty(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();

        assertTrue(builder1.fullyDominates(builder2, 42));

    }

    @Test
    void TestFullyDominateAfterAdd(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();


        // this
        builder1
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 4 , 4, 0), 8*60 + 1)) // (8h01 ,8h04, 4)
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 7 , 8, 0), 8*60 + 1)); // (8h01 ,8h07, 7)

        // that
        builder2
        .add(PackedCriteria.pack(8 * 60 + 3 , 2, 0)) // (na ,8h03, 2)
        .add(PackedCriteria.pack(8 * 60 + 2 , 3, 0)); // (na ,8h02, 3)

        

        System.out.println(builder1);
        System.out.println(builder2);

        // aucun tuple dans that ne se fait dominer par au moins un tuple dans this
        assertFalse(builder1.fullyDominates(builder2, 8*60)); 

        System.out.println(builder1);
        System.out.println(builder2);

        
    }
}
