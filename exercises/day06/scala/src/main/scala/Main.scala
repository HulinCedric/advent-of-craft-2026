object Main:
  def main(args: Array[String]): Unit =
    val code = RationCli.run(args.toSeq, System.out)
    System.out.flush()
    sys.exit(code)
