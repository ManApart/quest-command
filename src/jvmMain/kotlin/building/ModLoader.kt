package building

import conversation.dsl.DialogueTreeResource
import core.ai.behavior.BehaviorMaterialResource
import core.ai.behavior.BehaviorThingResource
import core.ai.packages.AIPackageTemplateResource
import core.body.BodyResource
import core.events.EventListener
import core.thing.activator.dsl.ActivatorResource
import core.thing.creature.CreatureResource
import core.thing.item.ItemResource
import core.utility.putAbsent
import crafting.RecipeResource
import crafting.material.MaterialResource
import kotlinx.coroutines.runBlocking
import quests.QuestResource
import quests.StoryEventResource
import status.conditions.ConditionResource
import status.effects.EffectResource
import system.help.dsl.HelpTopicResource
import traveling.location.location.LocationResource
import traveling.location.network.NetworkResource
import traveling.location.weather.WeatherResource
import java.io.File
import java.lang.reflect.ParameterizedType
import java.net.URI
import java.net.URLClassLoader
import java.util.jar.JarEntry
import java.util.jar.JarFile
import kotlin.jvm.java

fun loadMods() {
    ModManager.reset()
    val manifestFile = File("./mods/manifest.txt")
    val manifest = if (manifestFile.exists()) {
        manifestFile.readLines()
    } else listOf()

    runBlocking {
        manifest.mapNotNull { fileName ->
            val jarFile = File("./mods/$fileName.jar")
            if (jarFile.exists()) jarFile else null
        }
            .also { printModsFound(manifest, it) }
            .forEach { loadJar(it) }
    }
    if (manifest.isNotEmpty()) println("Loaded Mods")
}

private fun printModsFound(manifest: List<String>, jarFiles: List<File>) {
    if (manifest.isNotEmpty()) {
        if (manifest.size == jarFiles.size) {
            println("Found ${manifest.size} mods.")
        } else {
            val missing = manifest.mapNotNull { fileName ->
                val jarFile = File("./mods/$fileName.jar")
                if (!jarFile.exists()) fileName else null
            }
            println("Missing ${missing.size} mod jars: ${missing.joinToString()}")
        }
    }
}

@Suppress("UNCHECKED_CAST")
private suspend fun loadJar(jarFile: File) {
    val jar = JarFile(jarFile)

    val e = jar.entries()
    val urls = arrayOf(URI.create("jar:file:" + jarFile.absolutePath + "!/").toURL())
    val cl = URLClassLoader.newInstance(urls)

    while (e.hasMoreElements()) {
        val je = e.nextElement() as JarEntry

        if (je.isDirectory || !je.name.endsWith(".class")) continue
        val className = je.name.substring(0, je.name.length - ".class".length).replace('/', '.')
        val c: Class<*> = cl.loadClass(className)

        when {
            c.superclass == EventListener::class.java -> processListeners(c as Class<EventListener<*>>)
            c.interfaces.contains(ActivatorResource::class.java) -> processActivator(c as Class<ActivatorResource>)
            c.interfaces.contains(AIPackageTemplateResource::class.java) -> processAIPackageTemplateResource(c as Class<AIPackageTemplateResource>)
            c.interfaces.contains(BehaviorThingResource::class.java) -> processThingBehavior(c as Class<BehaviorThingResource>)
            c.interfaces.contains(BehaviorMaterialResource::class.java) -> processMaterialBehavior(c as Class<BehaviorMaterialResource>)
            c.interfaces.contains(BodyResource::class.java) -> processBody(c as Class<BodyResource>)
            c.interfaces.contains(CreatureResource::class.java) -> processCreature(c as Class<CreatureResource>)
            c.interfaces.contains(ConditionResource::class.java) -> processCondition(c as Class<ConditionResource>)
            c.interfaces.contains(DialogueTreeResource::class.java) -> processConversation(c as Class<DialogueTreeResource>)
            c.interfaces.contains(EffectResource::class.java) -> processEffect(c as Class<EffectResource>)
            c.interfaces.contains(HelpTopicResource::class.java) -> processHelpTopics(c as Class<HelpTopicResource>)
            c.interfaces.contains(ItemResource::class.java) -> processItem(c as Class<ItemResource>)
            c.interfaces.contains(LocationResource::class.java) -> processLocation(c as Class<LocationResource>)
            c.interfaces.contains(NetworkResource::class.java) -> processNetwork(c as Class<NetworkResource>)
            c.interfaces.contains(MaterialResource::class.java) -> processMaterial(c as Class<MaterialResource>)
            c.interfaces.contains(RecipeResource::class.java) -> processRecipe(c as Class<RecipeResource>)
            c.interfaces.contains(QuestResource::class.java) -> processQuest(c as Class<QuestResource>)
            c.interfaces.contains(WeatherResource::class.java) -> processWeather(c as Class<WeatherResource>)
        }
    }
}

private fun processListeners(c: Class<EventListener<*>>) {
    val eventName = ((c.genericSuperclass as ParameterizedType).actualTypeArguments.first() as Class<*>).simpleName
    ModManager.eventListeners.putAbsent(eventName, mutableListOf())
    ModManager.eventListeners[eventName]?.add(c.getDeclaredConstructor().newInstance())
}

private suspend fun processActivator(c: Class<ActivatorResource>) = ModManager.activators.addAll(c.getDeclaredConstructor().newInstance().values())
private fun processAIPackageTemplateResource(c: Class<AIPackageTemplateResource>) = ModManager.aiPackages.addAll(c.getDeclaredConstructor().newInstance().values)
private fun processThingBehavior(c: Class<BehaviorThingResource>) = ModManager.thingBehaviors.addAll(c.getDeclaredConstructor().newInstance().values)
private fun processMaterialBehavior(c: Class<BehaviorMaterialResource>) = ModManager.materialBehaviors.addAll(c.getDeclaredConstructor().newInstance().values)
private fun processBody(c: Class<BodyResource>) = ModManager.bodies.addAll(c.getDeclaredConstructor().newInstance().values)
private suspend fun processCreature(c: Class<CreatureResource>) = ModManager.creatures.addAll(c.getDeclaredConstructor().newInstance().values())
private fun processCondition(c: Class<ConditionResource>) = ModManager.conditions.addAll(c.getDeclaredConstructor().newInstance().values)
private suspend fun processConversation(c: Class<DialogueTreeResource>) = ModManager.conversations.addAll(c.getDeclaredConstructor().newInstance().values())
private fun processEffect(c: Class<EffectResource>) = ModManager.effects.addAll(c.getDeclaredConstructor().newInstance().values)
private suspend fun processItem(c: Class<ItemResource>) = ModManager.items.addAll(c.getDeclaredConstructor().newInstance().values())
private suspend fun processHelpTopics(c: Class<HelpTopicResource>) = ModManager.helpTopics.addAll(c.getDeclaredConstructor().newInstance().values())
private fun processLocation(c: Class<LocationResource>) = ModManager.locations.addAll(c.getDeclaredConstructor().newInstance().values)
private fun processNetwork(c: Class<NetworkResource>) = ModManager.networks.addAll(c.getDeclaredConstructor().newInstance().values)
private fun processMaterial(c: Class<MaterialResource>) = ModManager.materials.addAll(c.getDeclaredConstructor().newInstance().values)
private suspend fun processRecipe(c: Class<RecipeResource>) = ModManager.recipes.addAll(c.getDeclaredConstructor().newInstance().values())
private fun processQuest(c: Class<QuestResource>) = ModManager.quests.addAll(c.getDeclaredConstructor().newInstance().values)
private fun processWeather(c: Class<WeatherResource>) = ModManager.weather.addAll(c.getDeclaredConstructor().newInstance().values)
