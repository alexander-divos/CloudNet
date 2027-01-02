/*
 * Copyright 2019-present CloudNetService team & contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package eu.cloudnetservice.node.impl.command.sub;

import eu.cloudnetservice.driver.command.CommandInfo;
import eu.cloudnetservice.driver.impl.language.DefaultI18n;
import eu.cloudnetservice.driver.language.I18n;
import eu.cloudnetservice.driver.language.PropertiesTranslationProvider;
import eu.cloudnetservice.driver.module.Module;
import eu.cloudnetservice.driver.module.ModuleConfiguration;
import eu.cloudnetservice.driver.module.ModuleLifeCycle;
import eu.cloudnetservice.driver.module.ModuleProvider;
import eu.cloudnetservice.driver.module.ModuleWrapper;
import eu.cloudnetservice.node.command.CommandProvider;
import eu.cloudnetservice.node.impl.command.source.DriverCommandSource;
import eu.cloudnetservice.node.impl.console.animation.progressbar.ConsoleProgressWrappers;
import eu.cloudnetservice.node.impl.module.ModuleEntry;
import eu.cloudnetservice.node.impl.module.ModulesHolder;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

public final class CommandTableLocalizationTest {

  @Test
  public void testHelpTableHeaders() {
    var i18n = translations();
    var provider = Mockito.mock(CommandProvider.class);
    var info = new CommandInfo("help", Set.of("ask"), "cloudnet.command.help", "Show help", null, List.of("help"));
    Mockito.when(provider.commands()).thenReturn(List.of(info));
    var command = new HelpCommand(provider);

    var english = new DriverCommandSource();
    command.displayHelp(i18n, english);
    assertTable(english, List.of("Name(s)", "Description", "Permission"),
      List.of("help, ask", "Show help", "cloudnet.command.help"));

    i18n.selectLanguage(Locale.GERMANY);
    var german = new DriverCommandSource();
    command.displayHelp(i18n, german);
    assertTable(german, List.of("Name(n)", "Beschreibung", "Berechtigung"),
      List.of("help, ask", "Show help", "cloudnet.command.help"));
  }

  @Test
  public void testInstalledModuleTableHeaders() {
    var i18n = translations();
    var module = Mockito.mock(Module.class);
    Mockito.when(module.name()).thenReturn("ExampleModule");
    Mockito.when(module.version()).thenReturn("1.0");

    var configuration = new ModuleConfiguration(
      false, false, "example", "ExampleModule", "1.0", "example.Main",
      "Example description", "Example author", null, null, null, null, 0, null);
    var wrapper = Mockito.mock(ModuleWrapper.class);
    Mockito.when(wrapper.module()).thenReturn(module);
    Mockito.when(wrapper.moduleConfiguration()).thenReturn(configuration);
    Mockito.when(wrapper.moduleLifeCycle()).thenReturn(ModuleLifeCycle.STARTED);
    var provider = Mockito.mock(ModuleProvider.class);
    Mockito.when(provider.modules()).thenReturn(List.of(wrapper));
    var command = new ModulesCommand(
      provider, new ModulesHolder(List.of()), Mockito.mock(ConsoleProgressWrappers.class));

    var row = List.of("ExampleModule", "1.0", "Example author", "STARTED", "Example description");
    var english = new DriverCommandSource();
    command.listModules(i18n, english);
    assertTable(english, List.of("Name", "Version", "Author", "Lifecycle", "Description"), row);

    i18n.selectLanguage(Locale.GERMANY);
    var german = new DriverCommandSource();
    command.listModules(i18n, german);
    assertTable(german, List.of("Name", "Version", "Autor", "Lebenszyklus", "Beschreibung"), row);
  }

  @Test
  public void testAvailableModuleTableHeaders() {
    var i18n = translations();
    var entry = new ModuleEntry(
      true, "ExampleModule", "https://example.com", "1.0", "checksum", "Example description",
      "https://example.com/module.jar", List.of("Example author"), List.of(), List.of());
    var command = new ModulesCommand(
      Mockito.mock(ModuleProvider.class),
      new ModulesHolder(List.of(entry)),
      Mockito.mock(ConsoleProgressWrappers.class));

    var row = List.of("ExampleModule", "Example author", "Example description", "https://example.com");
    var english = new DriverCommandSource();
    command.listAvailableModules(i18n, english);
    assertTable(english, List.of("Name", "Author", "Description", "Website"), row);

    i18n.selectLanguage(Locale.GERMANY);
    var german = new DriverCommandSource();
    command.listAvailableModules(i18n, german);
    assertTable(german, List.of("Name", "Autor", "Beschreibung", "Webseite"), row);
  }

  @Test
  public void testEmptyHelpTableHeaders() {
    var i18n = translations();
    i18n.selectLanguage(Locale.GERMANY);
    var provider = Mockito.mock(CommandProvider.class);
    Mockito.when(provider.commands()).thenReturn(List.of());
    var source = new DriverCommandSource();

    new HelpCommand(provider).displayHelp(i18n, source);
    Assertions.assertEquals(1, source.messages().size());
    Assertions.assertEquals(
      List.of("Name(n)", "Beschreibung", "Berechtigung"),
      cells(source.messages().iterator().next()));
  }

  private static I18n translations() {
    var i18n = new DefaultI18n();
    for (var locale : List.of(Locale.US, Locale.GERMANY)) {
      var resource = "/lang/" + locale + ".properties";
      var stream = CommandTableLocalizationTest.class.getResourceAsStream(resource);
      Assertions.assertNotNull(stream);
      i18n.registerProvider(locale, PropertiesTranslationProvider.fromProperties(stream));
    }
    return i18n;
  }

  private static void assertTable(DriverCommandSource source, List<String> headers, List<String> row) {
    var lines = List.copyOf(source.messages());
    Assertions.assertEquals(3, lines.size());
    Assertions.assertEquals(headers, cells(lines.get(0)));
    Assertions.assertEquals(row, cells(lines.get(2)));
  }

  private static List<String> cells(String line) {
    return Arrays.stream(line.split("\\|"))
      .map(String::strip)
      .filter(cell -> !cell.isEmpty())
      .toList();
  }
}
