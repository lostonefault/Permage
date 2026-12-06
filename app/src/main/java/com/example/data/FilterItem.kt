package com.example.data

data class FilterItem(
  val id: String,
  val name: String,
  val description: String,
  val isFavorite: Boolean = false,
  // Color matrix or preset effect identifier
  val presetType: FilterPresetType = FilterPresetType.ORIGINAL
)

enum class FilterPresetType {
  ORIGINAL,
  VINTAGE,
  FILM,
  WARM,
  COOL,
  GOLDEN_HOUR,
  SOFT,
  MATTE,
  NOIR,
  RETRO,
  CINEMATIC,
  FADE,
  PORTRA,
  MONOCHROME
}

val permageFilters = listOf(
  FilterItem("original", "Original", "Pure captured moment", presetType = FilterPresetType.ORIGINAL),
  FilterItem("vintage", "Vintage", "Warm nostalgic hues", presetType = FilterPresetType.VINTAGE),
  FilterItem("film", "Film", "Classic analog grain & tone", presetType = FilterPresetType.FILM),
  FilterItem("warm", "Warm", "Golden hour glow", presetType = FilterPresetType.WARM),
  FilterItem("cool", "Cool", "Moody blue atmosphere", presetType = FilterPresetType.COOL),
  FilterItem("golden_hour", "Golden Hour", "Sun-kissed radiance", presetType = FilterPresetType.GOLDEN_HOUR),
  FilterItem("soft", "Soft", "Dreamy ethereal portrait", presetType = FilterPresetType.SOFT),
  FilterItem("matte", "Matte", "Subtle faded contrast", presetType = FilterPresetType.MATTE),
  FilterItem("noir", "Noir", "High-contrast dramatic mono", presetType = FilterPresetType.NOIR),
  FilterItem("retro", "Retro", "70s aesthetic warmth", presetType = FilterPresetType.RETRO),
  FilterItem("cinematic", "Cinematic", "Anamorphic teal & orange", presetType = FilterPresetType.CINEMATIC),
  FilterItem("fade", "Fade", "Delicate washed shadows", presetType = FilterPresetType.FADE),
  FilterItem("portra", "Portra", "Natural skin tones & warmth", presetType = FilterPresetType.PORTRA),
  FilterItem("monochrome", "Monochrome", "Timeless black & white", presetType = FilterPresetType.MONOCHROME),
)
