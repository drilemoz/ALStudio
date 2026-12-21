from pathlib import Path
root = Path(__file__).resolve().parents[1]
src = root / 'app/src/main/java/alsistemas/alstudio'
read = lambda n: (src / (n + '.kt')).read_text()
viewer, saved, editor, home, policy = map(read, ('ImageViewerDialog', 'SavedFrameDialog', 'EditorScreen', 'HomeScreens', 'ImageViewerPolicy'))
assert 'SavedFrameDialog(uri)' in editor and 'ImageViewerDialog(uri, savedFrame = true' in saved
assert 'Abrir imagem' not in saved and 'ACTION_VIEW' not in saved
assert 'detectDragGestures' in viewer and 'detectTransformGestures' in viewer
assert 'Maximizar janela' in viewer and 'Restaurar janela' in viewer and 'Fechar visualizador' in viewer
assert 'DialogProperties(usePlatformDefaultWidth = false)' in viewer
assert 'ImageViewerPolicy.clampOffset' in viewer and 'ImageViewerPolicy.clampImagePan' in viewer
assert 'openInputStream(uri)' in viewer and 'ImageDecoder.decodeBitmap' in viewer and 'Dispatchers.IO' in viewer
assert 'openOutputStream' not in viewer and '.compress(' not in viewer and 'MAX_EDGE = 2048' in policy
assert 'MediaOutputFolders.imageLabel' in viewer
assert 'HomeTool("image_viewer", "Visualizar imagem"' in home
assert 'imagePicker.launch(arrayOf("image/*"))' in home and 'viewerUri?.let { ImageViewerDialog' in home
assert (root / 'app/src/test/java/alsistemas/alstudio/ImageViewerPolicyTest.kt').exists()
assert (root / 'app/src/androidTest/java/alsistemas/alstudio/ImageViewerAndroidTest.kt').exists()
print('OK: visualizador único, janela móvel, zoom, leitura limitada e catálogo de arquivos')
