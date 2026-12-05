package com.christmastown.water;

/** Usage: ration &lt;elf name&gt; &lt;workshop stock in litres&gt; */
public final class Main {

    public static void main(String[] args) throws Exception {
        System.exit(RationCli.run(args, System.out));
    }
}
