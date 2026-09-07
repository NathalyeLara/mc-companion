package com.aikostar.companion.ai;

import com.google.gson.JsonObject;

/**
 * The handful of reads both consumers of {@code GET /api/v1/models} need.
 *
 * <p>The catalog is fetched twice, on purpose and from two sides — {@link FreeModels} on whatever
 * runs the AI call, {@code ModelCatalog} on the client that draws the list — and both of them have
 * to answer the same three questions about a model object. The questions belong here rather than
 * once per fetcher: a field that turns out to be missing, or a price that arrives as a string, is a
 * fact about OpenRouter's JSON and not about either caller.
 *
 * <p>Every read is total: a missing field, a field of the wrong shape, or a number that will not
 * parse all come back as the harmless answer rather than as an exception.
 */
public final class ModelJson {
    private ModelJson() {
    }

    /** A string field, or empty when it is missing or is not a plain value. */
    public static String string(JsonObject json, String field) {
        if (!json.has(field) || !json.get(field).isJsonPrimitive()) {
            return "";
        }
        return json.get(field).getAsString();
    }

    /** {@code context_length}, or 0 when it is missing or is not a number. */
    public static int contextLength(JsonObject model) {
        if (!model.has("context_length") || !model.get("context_length").isJsonPrimitive()) {
            return 0;
        }
        try {
            return model.get("context_length").getAsInt();
        } catch (RuntimeException e) {
            return 0;
        }
    }

    /**
     * Whether both token prices read as zero.
     *
     * <p>The {@code :free} suffix alone is not quite enough: a handful of entries charge per second
     * of audio or per image and still report zero for tokens, and the price is the only field that
     * settles it.
     */
    public static boolean isZeroPriced(JsonObject model) {
        if (!model.has("pricing") || !model.get("pricing").isJsonObject()) {
            return false;
        }
        JsonObject pricing = model.getAsJsonObject("pricing");
        return isZero(pricing, "prompt") && isZero(pricing, "completion");
    }

    /** A price field that reads as zero. Missing or unreadable counts as "not free". */
    private static boolean isZero(JsonObject pricing, String field) {
        String price = string(pricing, field);
        if (price.isEmpty()) {
            return false;
        }
        try {
            return Double.parseDouble(price) == 0.0D;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
