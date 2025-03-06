package ch.epfl.rechor.journey;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ch.epfl.rechor.journey.PackedCriteria;
import ch.epfl.rechor.journey.ParetoFront;

public class MyParetoFront_BuilderTest {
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
    }

    @Test
    void debugTest() {
        ParetoFront.Builder builder = new ParetoFront.Builder();


        builder.add(PackedCriteria.pack(8 * 60, 3, 0)); // 1
        System.out.println(builder.toString());

        builder.add(PackedCriteria.pack(8 * 60, 4, 0)); // 2
        System.out.println(builder.toString());

        builder.add(PackedCriteria.pack(8 * 60 + 4, 1, 0));// 6
        System.out.println(builder.toString());

        builder.add(PackedCriteria.pack(8 * 60 + 1, 2, 0)); // 3
        System.out.println(builder.toString());

        builder.add(PackedCriteria.pack(8 * 60 + 2, 1, 0));// 4
        System.out.println(builder.toString());

        builder.add(PackedCriteria.pack(8 * 60 + 3, 0, 0)); // 5
        System.out.println(builder.toString());
    }

    @Test
    void testAddnoPacked() {
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();
        builder1.add(PackedCriteria.pack(8 * 60, 3, 0));
        builder2.add(8*60,3,0);
        assertArrayEquals(builder1.getFrontier(), builder2.getFrontier());

    }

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
    }

    @Test
    void jeDetesteMaVie(){
        ParetoFront.Builder builder = new ParetoFront.Builder();

        
        builder.add(PackedCriteria.withDepMins(PackedCriteria.pack(9*60, 2, 0), 8*60)); //1 (8h00, 9h00, 2)
        assertArrayEquals(new long[]{PackedCriteria.withDepMins(PackedCriteria.pack(9*60, 2, 0), 8*60)}, builder.getFrontier());
        System.out.println(builder);

        builder.add(PackedCriteria.withDepMins(PackedCriteria.pack(9*60, 1, 0), 8*60+5)); //2 (8h05, 9h00. 1) domine 1
        assertArrayEquals(new long[]{PackedCriteria.withDepMins(PackedCriteria.pack(9*60, 1, 0), 8*60+5)}, builder.getFrontier());
        System.out.println(builder);
    }

    @Test
    void wompwomp() {
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();
        
        builder1.add(PackedCriteria.pack(8 * 60 + 2, 1, 0)); // (na, 8h02, 1)
        
        builder2.add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 1 , 0, 0), 8*60)); // (8h00 ,8h01, 0)
        
        assertTrue(builder2.fullyDominates(builder1, 8 * 60)); // this (8h00 ,8h01, 0) domine that (8h00, 8h02, 1)
    }

    @Test
    void apagnan(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();
        
        builder1
        .add(PackedCriteria.pack(8 * 60 + 5, 7, 0)) // 1.1 (na, 8h05, 7)
        .add(PackedCriteria.pack(8 * 60 + 6, 6, 0)) // 1.2 (na, 8h06, 6)
        .add(PackedCriteria.pack(8 * 60 + 7, 5, 0)) // 1.3 (na, 8h07, 5) 
        ; 
        
        builder2
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 5 , 6, 0), 8*60)) // 2.1 (8h00 ,8h05, 6) domine 1.1 et 1.2
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 6 , 5, 0), 8*60));  // 2.2 (8h00 ,8h06, 5) domine 1.2
        
        assertTrue(builder2.fullyDominates(builder1, 8 * 60));  // this builder2 doit dominer au moins that builder1

        builder1.add(PackedCriteria.pack(8 * 60, 0, 0)); // 1.4 (na, 8h00, 0) domine 2.1 et 2.2 ainsi que 1.1 et 1.2 et 1.3

        assertFalse(builder2.fullyDominates(builder1, 8 * 60)); // this builder2 ne domine aucun that builder1
    }

    @Test
    void quoicoubeh(){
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
        // on obtient pour builder1 :  2.3 (8h02 ,8h07, 3), 2.2 (8h04 ,8h05, 9),  1.2 (8h04 ,8h06, 6) 
        // builder 2 lui rest       : 2.3 (8h02 ,8h07, 3), 2.2 (8h04 ,8h05, 9)

        System.out.println(builder1);
        assertArrayEquals(new long[]{
            PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 5 , 9, 0), 8*60+4), // 2.2 (8h04 ,8h05, 9)
            PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 6 , 6, 0), 8*60+4), // 1.2 (8h04 ,8h06, 6) 
            PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 7 , 2, 0), 8*60+2), //  1.3 (8h02 ,8h07, 3)
        }, 
            builder1.getFrontier());

        assertFalse(builder2.fullyDominates(builder1, 8 * 60)); // vue que 1.3 et 2.2 se trouve dans builder 1 et qu'il ont comme heure de départ 8h00 ils n'en domine aucun
        assertFalse(builder1.fullyDominates(builder2, 8 * 60 + 4));// pareil mais cette fois ils ont 8h04 comme départ donc ils sont equal à eux même en tout cas

    }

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
    }


    @Test
    void todoTrouverUnNomDeTest(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();

        assertTrue(builder1.fullyDominates(builder2, 42));

    }

    @Test
    void LibererMoi(){
        ParetoFront.Builder builder1 = new ParetoFront.Builder();
        ParetoFront.Builder builder2 = new ParetoFront.Builder();


        builder1
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 4 , 4, 0), 8*60)); // (8h00 ,8h04, 4)

        builder2
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 6 , 4, 0), 8*60)); // (8h00 ,8h06, 4)


        // pour tout tuple dans this (builder1) est meilleur ou equivalent à au moins un tuple dans that (builder2) 
        //assertTrue(builder1.fullyDominates(builder2, 8*60)); 


        builder1
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 7 , 8, 0), 8*60 + 1)); // (8h01 ,8h07, 7)

        builder2
        .add(PackedCriteria.withDepMins(PackedCriteria.pack(8 * 60 + 8 , 7, 0), 8*60 + 1)); // (8h01 ,8h07, 7)

        System.out.println(builder1);
        System.out.println(builder2);

        assertFalse(builder1.fullyDominates(builder2, 8*60)); 
    }
}
