// ############################################################################
// #####  DO NOT TOUCH THIS FILE.   DO NOT EDIT IT.   DO NOT "FIX" IT.    #####
// #####  IT IS NOT THE PROBLEM.  IT IS THE JUDGE.                        #####
// #####  Same scenarios as acceptance.sh, written by Alberon's team.     #####
// #####  Black box: it only runs the ration program and compares what   #####
// #####  comes out. It explains nothing.                                #####
// ############################################################################
public class WhipAcceptanceTests
{
    [Theory]
    [InlineData("S01", "3.0", "Pip", "1800")]
    [InlineData("S02", "4.5", "Nutmeg", "1800")]
    [InlineData("S03", "2.0", "Tinsel", "1800")]
    [InlineData("S04", "3.0", "Jingle", "1800")]
    [InlineData("S05", "3.0", "Pip", "600")]
    [InlineData("S06", "1.5", "Pip", "300")]
    [InlineData("S07", "2.2", "Nutmeg", "300")]
    [InlineData("S08", "1.5", "Pip", "60")]
    [InlineData("S09", "1.5", "Pip", "0")]
    [InlineData("S10", "1.5", "Tinsel", "300")]
    [InlineData("S11", "3.0", "Ember", "100")]
    [InlineData("S12", "4.5", "Cinder", "100")]
    [InlineData("S13", "3.7", "Holly", "250")]
    [InlineData("S14", "2.9", "Sprig", "299")]
    [InlineData("S15", "2.0", "Clove", "200")]
    [InlineData("S16", "ERROR", "Pip", "-5")]
    [InlineData("S17", "ERROR", "Grinch", "1000")]
    public void Scenario(string id, string expected, string elf, string stock)
    {
        var output = new StringWriter();
        RationCli.Run([elf, stock], output);
        var actual = output.ToString().Split('\n')[0];

        if (expected == "ERROR")
            Assert.True(actual.StartsWith("ERROR"), $"{id}  input: {elf} {stock}  expected: ERROR  actual: {actual}");
        else
            Assert.True(actual == expected, $"{id}  input: {elf} {stock}  expected: {expected}  actual: {actual}");
    }
}
