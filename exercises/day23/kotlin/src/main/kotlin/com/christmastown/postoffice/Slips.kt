package com.christmastown.postoffice

import java.io.PrintStream

internal class Slips(private val run: RunFolder, private val catalog: Catalog) {

    fun stamp(child: String, town: String, gift: String, workshop: String, out: PrintStream, err: PrintStream): Int {
        val toy = catalog.canonical(gift)
        val price = catalog.find(toy)?.let { "${it.price} snow-coins" } ?: "price unknown"

        run.write(run.slips, Names.key(child, town), "child=$child\ntown=$town\ngift=$toy\nworkshop=$workshop\n")

        out.println("Stamped: $toy for $child ($town), built by $workshop. $price.")
        return 0
    }
}
