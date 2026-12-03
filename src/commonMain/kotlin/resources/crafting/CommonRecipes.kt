package resources.crafting

import core.properties.TagStrings.FOOD
import core.properties.TagStrings.SMALL
import core.thing.item.ItemManager
import core.thing.thing
import crafting.RecipeResource
import crafting.material.MaterialStrings.LEATHER
import crafting.recipes
import status.stat.*
import status.stat.SkillStrings.COOKING
import status.stat.SkillStrings.CRAFTSMANSHIP
import status.stat.SkillStrings.SMITHING

class CommonRecipes : RecipeResource {
    override suspend fun values() = recipes {
        recipe("Sliced Food") {
            verb("slice")
            skill(COOKING, 1)
            ingredient("Base") {
                tag(FOOD, "Slicable")
            }
            toolProps {
                tag("Sharp")
            }
            result {
                reference("Base")
                addTag("Sliced")
                removeTag("Slicable")
            }
        }

        recipe("Roasted Food") {
            verb("roast")
            skill(COOKING, 1)
            ingredient("Base") {
                tag("Raw")
            }
            toolProps {
                tag("Burning")
            }
            result {
                reference("Base")
                addTag("Roasted")
                removeTag("Raw")
            }
        }

        recipe("Cooked Food") {
            verb("cook")
            skill(COOKING, 2)
            ingredient("Base") {
                tag("Raw")
            }
            toolProps {
                tag("Range")
            }
            result {
                reference("Base")
                addTag("Cooked")
                removeTag("Raw")
            }
        }

        recipe("Bucket of Water") {
            verb("fill")
            ingredientNamed("Bucket")
            toolProps {
                tag("Water Source")
            }
            result("Bucket of Water")
        }

        recipe("Dough") {
            verb("mix")
            ingredientNamed("Wheat Flour")
            ingredientNamed("Bucket of Water")
            result("Bucket")
            result("Dough")
        }

        recipe("Apple Pie") {
            verb("bake")
            ingredient {
                name("Apple")
                tag("Sliced")
            }
            ingredientNamed("Pie Tin")
            ingredientNamed("Dough")
            skill(COOKING to 2)
            toolProps {
                tag("Range", "Burning")
            }
            result("Apple Pie")
        }

        recipe("Dagger") {
            ingredient("Ingot") {
                tag("Ingot")
                material("Metal")
                matches { crafter, ingredient, _ ->
                    canSmith(crafter, ingredient, 2f)
                }
            }
            ingredient("Inlay") {
                optional()
                tag("Gem")
                skill(SMITHING to 10)
            }
            ingredientNamed("Leather") {
                skill(CRAFTSMANSHIP to 1)
            }
            skill(SMITHING to 1)
            toolProps {
                tag("Forge", "Burning")
            }
            result {
                description("A dagger of the type of metal given, optionally with its handle inlaid with a gem.")
                produces { _, _, usedIngredients ->
                    val ingot = usedIngredients["Ingot"]!!.second
                    val metalUsed = ingot.body.baseMaterial.name
                    val metalQuality = ingot.body.baseMaterial.properties.values.getInt("Quality")
                    val inlay = usedIngredients["Inlay"]?.second
                    val inlayUsed = inlay?.body?.baseMaterial?.name ?: metalUsed
                    val inlayString = if (inlay != null) " inlaid with ${inlay.name}" else ""
                    thing("$metalUsed Dagger") {
                        body("Dagger") {
                            part("Handle") {
                                material(LEATHER)
                            }
                            part("Pommel") {
                                material(inlayUsed)
                            }
                            part("Guard") {
                                material(metalUsed)
                            }
                            part("Blade") {
                                material(metalUsed)
                            }
                        }
                        description("A $metalUsed Dagger$inlayString.")
                        equipToHoldOneHand()
                        props {
                            value("weight", 1)
                            value("slashDamage", metalQuality)
                            value("stabDamage", (metalQuality * 1.5).toInt())
                            value("range", 2)
                            tag("Weapon", "Sharp", SMALL, metalUsed, "Dagger")
                        }
                    }.build()
                }
            }
        }
        recipe("Dagger Components") {
            ingredient("Dagger") {
                tag("Dagger")
                matches { _, ingredient, _ ->
                    ingredient.body.parts.exists("Blade")
                }
                matches { crafter, ingredient, _ ->
                    canSmith(crafter, ingredient, 2f)
                }
            }
            toolProps {
                tag("Forge", "Burning")
            }
            result {
                description("the blade's metal, smelted down into an ingot")
                produces { _, _, usedIngredients ->
                    val dagger = usedIngredients["Dagger"]!!.second
                    val metalUsed = dagger.body.parts.get("Blade").material.name
                    ItemManager.getItem("$metalUsed Ingot")
                }
            }
            result {
                shouldProduce { crafter, _, usedIngredients ->
                    val dagger = usedIngredients["Dagger"]!!.second
                    if (!canSmith(crafter, dagger, 2.5f)) return@shouldProduce false

                    val daggerParts = dagger.body.parts
                    if (!daggerParts.exists("Blade") || !daggerParts.exists("Pommel")) return@shouldProduce false

                    val metalUsed = daggerParts.get("Blade").material.name
                    val inlay = daggerParts.get("Pommel").material.name
                    metalUsed != inlay
                }
                description("the inlaid gem, if it exists")
                produces { _, _, usedIngredients ->
                    val dagger = usedIngredients["Dagger"]!!.second
                    val inlayUsed = dagger.body.parts.get("Pommel").material.name
                    thing("Gem") {
                        body {
                            mat(inlayUsed)
                        }
                        description("A shining gemstone.")
                        props {
                            tag("Gem", SMALL)
                        }
                    }.build()
                }
            }
        }
    }
}
