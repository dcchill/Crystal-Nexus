package net.crystalnexus.network;

import net.crystalnexus.network.payload.C2S_RequestPage;
import net.crystalnexus.network.C2S_Withdraw;
import net.crystalnexus.network.payload.C2S_DepotCliRequest;
import net.crystalnexus.network.payload.C2S_DepotJeiRecipes;
import net.crystalnexus.network.payload.C2S_DepotCraftingRequest;
import net.crystalnexus.network.payload.C2S_DepotProgramRequest;
import net.crystalnexus.network.payload.C2S_DepotCableFilter;
import net.crystalnexus.network.payload.S2C_SendPage;
import net.crystalnexus.network.payload.S2C_DepotCliResponse;
import net.crystalnexus.network.payload.S2C_DepotCraftingResponse;
import net.crystalnexus.network.payload.S2C_DepotProgramsResponse;
import net.crystalnexus.network.payload.S2C_BlackHoleVisual;
import net.crystalnexus.network.payload.S2C_RailgunBeam;
import net.crystalnexus.network.payload.S2C_OreScanResult;
import net.crystalnexus.network.payload.S2C_OrbitalStrikeBeam;
import net.crystalnexus.network.payload.S2C_ZeroPointPreview;
import net.crystalnexus.network.payload.S2C_MaterialProfiles;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = DepotNetIds.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModNetworking {

	@SubscribeEvent
	public static void register(final RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(DepotNetIds.NETWORK_VERSION);
		r.playToClient(OpenFieldGuide.TYPE, OpenFieldGuide.STREAM_CODEC, OpenFieldGuide::handle);
        r.playToServer(ConveyorFilterTagSelect.TYPE, ConveyorFilterTagSelect.STREAM_CODEC, ConveyorFilterTagSelect::handle);
        PayloadRegistrar drones = event.registrar("2");
        drones.playToServer(DroneControl.TYPE, DroneControl.STREAM_CODEC, DroneControl::handle);
        drones.playToClient(DroneState.TYPE, DroneState.STREAM_CODEC, DroneState::handle);
        r.playToClient(net.crystalnexus.network.payload.S2C_MeteorScannerTarget.TYPE,
            net.crystalnexus.network.payload.S2C_MeteorScannerTarget.STREAM_CODEC, ClientHandlers::onMeteorScannerTarget);
        r.playToClient(net.crystalnexus.network.payload.S2C_CelestialTracking.TYPE, net.crystalnexus.network.payload.S2C_CelestialTracking.STREAM_CODEC, net.crystalnexus.network.payload.S2C_CelestialTracking::handle);
		r.playToServer(net.crystalnexus.network.payload.C2S_HeavenshatterControls.TYPE, net.crystalnexus.network.payload.C2S_HeavenshatterControls.STREAM_CODEC, net.crystalnexus.network.payload.C2S_HeavenshatterControls::handle);
		r.playToServer(AssemblyLineRequest.TYPE, AssemblyLineRequest.STREAM_CODEC, AssemblyLineRequest::handle);
		r.playToServer(AssemblyLineGraphEdit.TYPE, AssemblyLineGraphEdit.STREAM_CODEC, AssemblyLineGraphEdit::handle);
		r.playToServer(AssemblyLineRecipeSelect.TYPE, AssemblyLineRecipeSelect.STREAM_CODEC, AssemblyLineRecipeSelect::handle);
		r.playToServer(AssemblyLineItemConfigure.TYPE, AssemblyLineItemConfigure.STREAM_CODEC, AssemblyLineItemConfigure::handle);
		r.playToServer(AssemblyLineJeiRecipeSelect.TYPE, AssemblyLineJeiRecipeSelect.STREAM_CODEC, AssemblyLineJeiRecipeSelect::handle);
		r.playToServer(AssemblyLineSlotsSet.TYPE, AssemblyLineSlotsSet.STREAM_CODEC, AssemblyLineSlotsSet::handle);
		r.playToServer(AssemblyLineSlotConfigure.TYPE, AssemblyLineSlotConfigure.STREAM_CODEC, AssemblyLineSlotConfigure::handle);
		r.playToServer(AssemblyLineFluidConfigure.TYPE, AssemblyLineFluidConfigure.STREAM_CODEC, AssemblyLineFluidConfigure::handle);

		r.playToServer(C2S_RequestPage.TYPE, C2S_RequestPage.STREAM_CODEC, ServerHandlers::onRequestPage);
		r.playToServer(C2S_Withdraw.TYPE,     C2S_Withdraw.STREAM_CODEC,     ServerHandlers::onWithdraw);
		r.playToServer(C2S_DepotCliRequest.TYPE, C2S_DepotCliRequest.STREAM_CODEC, ServerHandlers::onDepotCliRequest);
		r.playToServer(C2S_DepotJeiRecipes.TYPE, C2S_DepotJeiRecipes.STREAM_CODEC, ServerHandlers::onDepotJeiRecipes);
		r.playToServer(C2S_DepotCraftingRequest.TYPE, C2S_DepotCraftingRequest.STREAM_CODEC, ServerHandlers::onDepotCraftingRequest);
		r.playToServer(C2S_DepotProgramRequest.TYPE, C2S_DepotProgramRequest.STREAM_CODEC, ServerHandlers::onDepotProgramRequest);
		r.playToServer(C2S_DepotCableFilter.TYPE, C2S_DepotCableFilter.STREAM_CODEC, ServerHandlers::onDepotCableFilter);

		r.playToClient(S2C_SendPage.TYPE, S2C_SendPage.STREAM_CODEC, ClientHandlers::onSendPage);
		r.playToClient(S2C_DepotCliResponse.TYPE, S2C_DepotCliResponse.STREAM_CODEC, ClientHandlers::onDepotCliResponse);
		r.playToClient(S2C_DepotCraftingResponse.TYPE, S2C_DepotCraftingResponse.STREAM_CODEC, ClientHandlers::onDepotCraftingResponse);
		r.playToClient(S2C_DepotProgramsResponse.TYPE, S2C_DepotProgramsResponse.STREAM_CODEC, ClientHandlers::onDepotProgramsResponse);

		r.playToClient(S2C_OreScanResult.TYPE, S2C_OreScanResult.STREAM_CODEC, ClientHandlers::onOreScanResult);

		r.playToClient(S2C_ZeroPointPreview.TYPE, S2C_ZeroPointPreview.STREAM_CODEC, ClientHandlers::onZeroPointPreview);
		r.playToClient(S2C_RailgunBeam.TYPE, S2C_RailgunBeam.STREAM_CODEC, ClientHandlers::onRailgunBeam);
		r.playToClient(S2C_BlackHoleVisual.TYPE, S2C_BlackHoleVisual.STREAM_CODEC, ClientHandlers::onBlackHoleVisual);
		r.playToClient(S2C_OrbitalStrikeBeam.TYPE, S2C_OrbitalStrikeBeam.STREAM_CODEC, ClientHandlers::onOrbitalStrikeBeam);
		r.playToClient(S2C_MaterialProfiles.TYPE, S2C_MaterialProfiles.STREAM_CODEC, ClientHandlers::onMaterialProfiles);

	}
}
