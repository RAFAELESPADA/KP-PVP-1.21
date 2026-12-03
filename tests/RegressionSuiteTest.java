import org.junit.jupiter.api.Test;

final class RegressionSuiteTest {
    @Test void buildVersion() throws Exception { BuildVersionTest.main(new String[0]); }
    @Test void modernization() throws Exception { ModernizationTest.main(new String[0]); }
    @Test void abilityRegistry() throws Exception { AbilityRegistryTest.main(new String[0]); }
    @Test void sessionPersistence() throws Exception { SessionPersistenceTest.main(new String[0]); }
    @Test void roundRegistry() throws Exception { RoundRegistryTest.main(new String[0]); }
    @Test void presentationLogic() throws Exception { PresentationLogicTest.main(new String[0]); }
    @Test void registryEdgeCases() throws Exception { RegistryEdgeCasesTest.main(new String[0]); }
    @Test void gameplayRules() { GameplayRulesTest.main(new String[0]); }
}
